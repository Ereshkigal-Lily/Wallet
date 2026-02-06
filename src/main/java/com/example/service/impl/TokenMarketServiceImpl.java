package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.dto.TokenInfoDTO;
import com.example.entity.po.TokenMetadata;
import com.example.mapper.TokenMetadataMapper;
import com.example.rate.provider.FiatExchangeRateProvider;
import com.example.service.TokenMarketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 代币行情服务实现类
 * 对接 CoinGecko API，动态获取 CNY/USD 汇率
 */
@Slf4j
@Service
public class TokenMarketServiceImpl implements TokenMarketService {

    @Autowired
    private TokenMetadataMapper tokenMetadataMapper;

    @Autowired
    private FiatExchangeRateProvider fiatExchangeRateProvider;

    @Value("${third-party.coingecko.api-url}")
    private String coinGeckoApiUrl;

    @Value("${third-party.coingecko.api-key:}")
    private String coinGeckoApiKey;

    @Value("${third-party.coingecko.timeout:10000}")
    private Integer timeout;

    private final RestTemplate restTemplate = new RestTemplate();

    // CNY/USD 汇率缓存（动态从 FiatExchangeRateProvider 获取）
    private volatile BigDecimal cnyUsdRate = new BigDecimal("7.2"); // 默认值，启动时会更新

    @Override
    @Cacheable(value = "hotTokens", key = "#chainType != null ? #chainType : 'ALL'")
    public List<TokenInfoDTO> getHotTokens(String chainType) {
        try {
            // 从数据库查询热门代币
            List<TokenMetadata> hotTokens = tokenMetadataMapper.selectHotTokens(chainType);

            if (hotTokens == null || hotTokens.isEmpty()) {
                log.warn("未找到热门代币，尝试从 CoinGecko 同步");
                syncHotTokenPrices();
                hotTokens = tokenMetadataMapper.selectHotTokens(chainType);
            }

            // 转换为 DTO
            return hotTokens.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取热门代币失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取热门代币失败");
        }
    }

    @Override
    @Cacheable(value = "tokenSearch", key = "#keyword")
    public List<TokenInfoDTO> searchTokens(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "搜索关键词不能为空");
            }

            // 先从数据库搜索
            List<TokenMetadata> tokens = tokenMetadataMapper.searchTokens(keyword.trim());

            // 转换为 DTO
            return tokens.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("搜索代币失败: keyword={} - {}", keyword, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "搜索代币失败");
        }
    }

    @Override
    @Cacheable(value = "tokenPrice", key = "#chainType + '_' + (#contractAddress != null ? #contractAddress : 'native')")
    public Map<String, Object> getTokenPrice(String chainType, String contractAddress) {
        try {
            TokenMetadata token = tokenMetadataMapper.selectByChainAndContract(chainType, contractAddress);

            if (token == null) {
                throw new BusinessException(ResponseCodeEnum.ASSET_NOT_FOUND, "代币不存在");
            }

            // 如果价格数据超过5分钟，尝试从 CoinGecko 更新
            if (token.getPriceUpdatedTime() == null ||
                    (System.currentTimeMillis() - token.getPriceUpdatedTime().getTime()) > 300000) {
                updateTokenPriceFromCoinGecko(token);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("symbol", token.getSymbol());
            result.put("priceUsd", token.getCurrentPriceUsd());
            result.put("priceCny", token.getCurrentPriceUsd() != null ?
                    token.getCurrentPriceUsd().multiply(cnyUsdRate) : null);
            result.put("priceChange24h", token.getPriceChange24h());
            result.put("marketCap", token.getMarketCap());
            result.put("volume24h", token.getVolume24h());
            result.put("updatedTime", token.getPriceUpdatedTime());

            return result;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取代币价格失败: chainType={}, contractAddress={} - {}",
                    chainType, contractAddress, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.ASSET_QUERY_FAILED, "获取代币价格失败");
        }
    }

    @Override
    public TokenInfoDTO getTokenInfo(String chainType, String contractAddress) {
        try {
            TokenMetadata token = tokenMetadataMapper.selectByChainAndContract(chainType, contractAddress);

            if (token == null) {
                throw new BusinessException(ResponseCodeEnum.ASSET_NOT_FOUND, "代币不存在");
            }

            return convertToDTO(token);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取代币信息失败: chainType={}, contractAddress={} - {}",
                    chainType, contractAddress, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.ASSET_QUERY_FAILED, "获取代币信息失败");
        }
    }

    @Override
    @Scheduled(fixedDelay = 300000) // 每5分钟同步一次
    public void syncHotTokenPrices() {
        try {
            log.info("开始同步热门代币价格...");

            // 查询所有热门代币
            List<TokenMetadata> hotTokens = tokenMetadataMapper.selectHotTokens(null);

            if (hotTokens == null || hotTokens.isEmpty()) {
                log.warn("没有热门代币需要同步");
                return;
            }

            // 获取所有 CoinGecko ID
            String ids = hotTokens.stream()
                    .map(TokenMetadata::getCoingeckoId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining(","));

            if (ids.isEmpty()) {
                log.warn("没有有效的 CoinGecko ID");
                return;
            }

            // 调用 CoinGecko API
            String url = String.format(
                    "%s/simple/price?ids=%s&vs_currencies=usd&include_market_cap=true&include_24hr_vol=true&include_24hr_change=true",
                    coinGeckoApiUrl, ids
            );

            // 如果配置了 API Key，添加到请求中（CoinGecko 使用 x_cg_demo_api_key 参数）
            if (coinGeckoApiKey != null && !coinGeckoApiKey.isEmpty()) {
                url += "&x_cg_demo_api_key=" + coinGeckoApiKey;
            }


            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Map<String, Object>>> response =
                    (ResponseEntity<Map<String, Map<String, Object>>>) (Object) restTemplate.getForEntity(url, Map.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.error("CoinGecko API 调用失败");
                return;
            }

            Map<String, Map<String, Object>> priceData = response.getBody();

            // 更新每个代币的价格
            int updated = 0;
            for (TokenMetadata token : hotTokens) {
                if (token.getCoingeckoId() != null && priceData.containsKey(token.getCoingeckoId())) {
                    Map<String, Object> data = priceData.get(token.getCoingeckoId());

                    token.setCurrentPriceUsd(convertToBigDecimal(data.get("usd")));
                    token.setPriceChange24h(convertToBigDecimal(data.get("usd_24h_change")));
                    token.setMarketCap(convertToBigDecimal(data.get("usd_market_cap")));
                    token.setVolume24h(convertToBigDecimal(data.get("usd_24h_vol")));
                    token.setPriceUpdatedTime(new Date());
                    token.setUpdatedTime(new Date());

                    int rows = tokenMetadataMapper.updateById(token);
                    if (rows > 0) {
                        updated++;
                    }
                }
            }

            log.info("热门代币价格同步完成，更新了 {} 个代币", updated);

        } catch (Exception e) {
            log.error("同步热门代币价格失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public boolean saveOrUpdateToken(TokenMetadata tokenMetadata) {
        try {
            TokenMetadata existing = tokenMetadataMapper.selectByChainAndContract(
                    tokenMetadata.getChainType(),
                    tokenMetadata.getContractAddress()
            );

            if (existing != null) {
                // 更新
                tokenMetadata.setId(existing.getId());
                tokenMetadata.setUpdatedTime(new Date());
                return tokenMetadataMapper.updateById(tokenMetadata) > 0;
            } else {
                // 插入
                tokenMetadata.setCreatedTime(new Date());
                tokenMetadata.setUpdatedTime(new Date());
                return tokenMetadataMapper.insert(tokenMetadata) > 0;
            }

        } catch (Exception e) {
            log.error("保存代币元数据失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 从 CoinGecko 更新单个代币价格
     */
    private void updateTokenPriceFromCoinGecko(TokenMetadata token) {
        try {
            if (token.getCoingeckoId() == null) {
                return;
            }

            String url = String.format(
                    "%s/simple/price?ids=%s&vs_currencies=usd&include_market_cap=true&include_24hr_vol=true&include_24hr_change=true",
                    coinGeckoApiUrl, token.getCoingeckoId()
            );

            // 如果配置了 API Key，添加到请求中
            if (coinGeckoApiKey != null && !coinGeckoApiKey.isEmpty()) {
                url += "&x_cg_demo_api_key=" + coinGeckoApiKey;
            }

            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Map<String, Object>>> response =
                    (ResponseEntity<Map<String, Map<String, Object>>>) (Object) restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Map<String, Object>> priceData = response.getBody();

                if (priceData.containsKey(token.getCoingeckoId())) {
                    Map<String, Object> data = priceData.get(token.getCoingeckoId());

                    token.setCurrentPriceUsd(convertToBigDecimal(data.get("usd")));
                    token.setPriceChange24h(convertToBigDecimal(data.get("usd_24h_change")));
                    token.setMarketCap(convertToBigDecimal(data.get("usd_market_cap")));
                    token.setVolume24h(convertToBigDecimal(data.get("usd_24h_vol")));
                    token.setPriceUpdatedTime(new Date());
                    token.setUpdatedTime(new Date());

                    tokenMetadataMapper.updateById(token);
                }
            }

        } catch (Exception e) {
            log.error("更新代币价格失败: coingeckoId={} - {}", token.getCoingeckoId(), e.getMessage());
        }
    }

    /**
     * 转换为 DTO
     */
    private TokenInfoDTO convertToDTO(TokenMetadata token) {
        TokenInfoDTO dto = new TokenInfoDTO();
        BeanUtils.copyProperties(token, dto);

        dto.setIsHot(token.getIsHot() != null && token.getIsHot() == 1);

        // 计算人民币价格
        if (token.getCurrentPriceUsd() != null) {
            dto.setCurrentPriceCny(token.getCurrentPriceUsd().multiply(cnyUsdRate));
        }

        return dto;
    }

    /**
     * 转换为 BigDecimal
     */
    private BigDecimal convertToBigDecimal(Object value) {
        if (value == null) {
            return null;
        }

        try {
            if (value instanceof Number) {
                return new BigDecimal(value.toString());
            }
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            log.warn("转换为 BigDecimal 失败: value={}", value);
            return null;
        }
    }

    /**
     * 启动时初始化汇率
     */
    @PostConstruct
    private void initCnyUsdRate() {
        updateCnyUsdRate();
        log.info("初始化 CNY/USD 汇率: {}", cnyUsdRate);
    }

    /**
     * 定时更新汇率（每小时）
     */
    @Scheduled(fixedDelay = 3600000)
    private void updateCnyUsdRate() {
        try {
            // 从 FiatExchangeRateProvider 动态获取 CNY/USD 汇率
            BigDecimal newRate = fiatExchangeRateProvider.getCnyToUsdRate();

            if (newRate != null && newRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal oldRate = cnyUsdRate;
                cnyUsdRate = newRate;
                log.info("CNY/USD 汇率已更新: {} -> {}", oldRate, cnyUsdRate);
            } else {
                log.warn("获取到的汇率无效，保持当前汇率: {}", cnyUsdRate);
            }

        } catch (Exception e) {
            log.debug("更新 CNY/USD 汇率失败，保持当前汇率: {} - {}", cnyUsdRate, e.getMessage());
        }
    }
}

