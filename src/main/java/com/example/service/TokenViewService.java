package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Tokenview 区块链数据服务
 * 用于获取各链最新区块高度等信息
 * API 文档: https://services.tokenview.io/docs
 */
@Slf4j
@Service
public class TokenViewService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${third-party.tokenview.api-url}")
    private String apiUrl;

    @Value("${third-party.tokenview.api-key}")
    private String apiKey;

    @Value("${third-party.tokenview.timeout:10}")
    private int timeout;

    @Value("${third-party.tokenview.cache-enabled:true}")
    private boolean cacheEnabled;

    @Value("${third-party.tokenview.cache-ttl:60}")
    private long cacheTtl;

    private static final String CACHE_KEY = "tokenview:latest-heights";

    /**
     * 链类型映射（项目中的链类型 -> Tokenview 链符号）
     */
    private static final Map<String, String> CHAIN_TYPE_MAP = new HashMap<>();

    static {
        CHAIN_TYPE_MAP.put("ETH", "eth");
        CHAIN_TYPE_MAP.put("BSC", "bsc");
        CHAIN_TYPE_MAP.put("Polygon", "matic");
        CHAIN_TYPE_MAP.put("MATIC", "matic");
        CHAIN_TYPE_MAP.put("BTC", "btc");
        CHAIN_TYPE_MAP.put("LTC", "ltc");
        CHAIN_TYPE_MAP.put("TRX", "trx");
        CHAIN_TYPE_MAP.put("ETC", "etc");
        CHAIN_TYPE_MAP.put("BCH", "bch");
        CHAIN_TYPE_MAP.put("DOGE", "doge");
        CHAIN_TYPE_MAP.put("DASH", "dash");
        CHAIN_TYPE_MAP.put("RVN", "rvn");
        CHAIN_TYPE_MAP.put("DGB", "dgb");
        CHAIN_TYPE_MAP.put("USDT", "usdt");
        CHAIN_TYPE_MAP.put("Optimism", "ops");
        CHAIN_TYPE_MAP.put("OPS", "ops");
        CHAIN_TYPE_MAP.put("BEACON", "beacon");
    }

    public TokenViewService(
            WebClient.Builder webClientBuilder,
            ObjectMapper objectMapper,
            RedisTemplate<String, Object> redisTemplate) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取所有链的最新区块高度
     * 
     * @return Map<链符号小写, 区块高度字符串>
     */
    public Map<String, String> getLatestBlockHeights() {
        try {
            // 尝试从缓存获取
            if (cacheEnabled) {
                @SuppressWarnings("unchecked")
                Map<String, String> cached = (Map<String, String>) redisTemplate.opsForValue().get(CACHE_KEY);
                if (cached != null) {
                    log.debug("从缓存获取 Tokenview 区块高度数据");
                    return cached;
                }
            }

            // 构建请求 URL
            String url = String.format("%s/block/latest/height?apikey=%s", apiUrl, apiKey);

            log.debug("调用 Tokenview API: {}", url.replace(apiKey, "***"));

            // 发起 HTTP 请求
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            // 解析响应
            Map<String, String> heights = parseResponse(response);

            // 存入缓存
            if (cacheEnabled && heights != null) {
                redisTemplate.opsForValue().set(CACHE_KEY, heights, cacheTtl, TimeUnit.SECONDS);
                log.debug("保存 Tokenview 区块高度数据到缓存，TTL={}秒", cacheTtl);
            }

            log.info("成功获取 Tokenview 区块高度数据，链数量: {}", heights.size());
            return heights;

        } catch (Exception e) {
            log.error("获取 Tokenview 区块高度失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "获取 Tokenview 区块高度失败: " + e.getMessage());
        }
    }

    /**
     * 解析 API 响应
     * 响应格式:
     * {
     *   "code": 1,
     *   "msg": "成功",
     *   "enMsg": "SUCCESS",
     *   "data": {
     *     "ETH": "24244015",
     *     "eth": "24244015",
     *     "BSC": "75516629",
     *     "bsc": "75516629",
     *     ...
     *   }
     * }
     */
    private Map<String, String> parseResponse(String response) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);

            // 检查 code 字段
            JsonNode codeNode = rootNode.get("code");
            if (codeNode == null || codeNode.asInt() != 1) {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                String enMsg = rootNode.has("enMsg") ? rootNode.get("enMsg").asText() : "";
                log.error("Tokenview API 返回错误: code={}, msg={}, enMsg={}", 
                        codeNode != null ? codeNode.asInt() : "null", msg, enMsg);
                throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                        "Tokenview API 错误: " + msg);
            }

            // 获取 data 字段
            JsonNode dataNode = rootNode.get("data");
            if (dataNode == null) {
                log.error("Tokenview API 返回数据为空");
                throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                        "Tokenview API 返回数据为空");
            }

            // 解析 data 字段，统一转为小写键
            Map<String, String> heights = new HashMap<>();
            dataNode.fields().forEachRemaining(entry -> {
                String chainSymbol = entry.getKey().toLowerCase(); // 统一转为小写
                String height = entry.getValue().asText();
                heights.put(chainSymbol, height);
            });

            return heights;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析 Tokenview API 响应失败: {}", response, e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "解析 Tokenview API 响应失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定链的最新区块高度
     * 
     * @param chainType 链类型（ETH, BSC, Polygon 等）
     * @return 最新区块高度，失败或高度为0返回 null
     */
    public Long getLatestHeightForChain(String chainType) {
        try {
            Map<String, String> heights = getLatestBlockHeights();
            String chainSymbol = CHAIN_TYPE_MAP.get(chainType);

            if (chainSymbol == null) {
                log.warn("不支持的链类型: {}", chainType);
                return null;
            }

            // Tokenview 返回的链名统一转为小写查找
            String heightStr = heights.get(chainSymbol.toLowerCase());
            if (heightStr == null) {
                log.warn("Tokenview 未返回链 {} 的区块高度", chainType);
                return null;
            }

            try {
                long height = Long.parseLong(heightStr);
                // 某些链返回 "0"，表示不可用
                if (height == 0) {
                    log.debug("链 {} 的区块高度为 0，可能暂不支持", chainType);
                    return null;
                }
                return height;
            } catch (NumberFormatException e) {
                log.error("解析区块高度失败: chain={}, height={}", chainType, heightStr, e);
                return null;
            }

        } catch (Exception e) {
            log.error("获取链 {} 最新区块高度失败: {}", chainType, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 获取指定链的最新区块高度（安全版本，失败返回默认值）
     * 
     * @param chainType 链类型
     * @param defaultValue 默认值（当获取失败时返回）
     * @return 最新区块高度
     */
    public Long getLatestHeightForChainSafe(String chainType, Long defaultValue) {
        Long height = getLatestHeightForChain(chainType);
        return height != null ? height : defaultValue;
    }

    /**
     * 检查链是否同步（比较本地扫描的区块高度和 Tokenview 的最新高度）
     * 
     * @param chainType 链类型
     * @param localBlockHeight 本地扫描的区块高度
     * @param maxDiff 允许的最大差值（默认 10 个区块）
     * @return 是否同步（差值在合理范围内）
     */
    public boolean isChainSynced(String chainType, Long localBlockHeight, int maxDiff) {
        if (localBlockHeight == null) {
            return false;
        }

        Long latestHeight = getLatestHeightForChain(chainType);
        if (latestHeight == null) {
            log.warn("无法获取链 {} 最新区块高度，跳过同步检查", chainType);
            return true; // 无法获取时，假设已同步
        }

        long diff = latestHeight - localBlockHeight;
        boolean synced = diff <= maxDiff && diff >= 0;

        if (!synced) {
            log.warn("链 {} 未同步，本地: {}, 最新: {}, 差值: {}",
                    chainType, localBlockHeight, latestHeight, diff);
        } else {
            log.debug("链 {} 已同步，本地: {}, 最新: {}, 差值: {}",
                    chainType, localBlockHeight, latestHeight, diff);
        }

        return synced;
    }

    /**
     * 检查链是否同步（默认允许 10 个区块差值）
     */
    public boolean isChainSynced(String chainType, Long localBlockHeight) {
        return isChainSynced(chainType, localBlockHeight, 10);
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        try {
            redisTemplate.delete(CACHE_KEY);
            log.info("清除 Tokenview 缓存成功");
        } catch (Exception e) {
            log.error("清除 Tokenview 缓存失败", e);
        }
    }

    /**
     * 检查服务是否可用
     */
    public boolean isAvailable() {
        try {
            Map<String, String> heights = getLatestBlockHeights();
            return heights != null && !heights.isEmpty();
        } catch (Exception e) {
            log.warn("Tokenview 服务不可用: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取支持的链列表及其最新区块高度（排除高度为0的链）
     */
    public Map<String, Long> getAvailableChains() {
        Map<String, Long> availableChains = new HashMap<>();
        Map<String, String> heights = getLatestBlockHeights();
        
        for (Map.Entry<String, String> entry : heights.entrySet()) {
            try {
                long height = Long.parseLong(entry.getValue());
                if (height > 0) {
                    availableChains.put(entry.getKey(), height);
                }
            } catch (NumberFormatException e) {
                log.warn("解析区块高度失败: chain={}, height={}", entry.getKey(), entry.getValue());
            }
        }
        
        return availableChains;
    }
}
