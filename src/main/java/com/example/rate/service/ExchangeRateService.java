package com.example.rate.service;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.rate.model.RateResult;
import com.example.rate.provider.ExchangeRateProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 汇率服务
 * 提供汇率查询、转换、缓存等功能
 */
@Slf4j
@Service
public class ExchangeRateService {

    @Autowired
    private ExchangeRateProvider exchangeRateProvider;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${exchange.rate.cache.enabled:true}")
    private boolean cacheEnabled;

    @Value("${exchange.rate.cache.ttl:300}")
    private long cacheTtl;

    // Redis 缓存key前缀
    private static final String RATE_CACHE_PREFIX = "exchange:rate:";

    /**
     * 获取汇率
     * @param fromSymbol 源币种
     * @param toSymbol 目标币种
     * @return 汇率结果
     */
    public RateResult getRate(String fromSymbol, String toSymbol) {
        try {
            // 标准化币种符号
            fromSymbol = fromSymbol.toUpperCase();
            toSymbol = toSymbol.toUpperCase();

            // 如果源币种和目标币种相同，返回1
            if (fromSymbol.equals(toSymbol)) {
                return RateResult.of(fromSymbol, toSymbol, BigDecimal.ONE, "DIRECT");
            }

            // 尝试从缓存获取
            if (cacheEnabled) {
                RateResult cachedRate = getRateFromCache(fromSymbol, toSymbol);
                if (cachedRate != null) {
                    log.info("从缓存获取汇率: {} -> {} = {}", fromSymbol, toSymbol, cachedRate.getRate());
                    return cachedRate;
                }
            }

            // 从提供商获取汇率
            BigDecimal rate = exchangeRateProvider.getRate(fromSymbol, toSymbol);
            RateResult result = RateResult.of(fromSymbol, toSymbol, rate, 
                    exchangeRateProvider.getProviderName());

            // 存入缓存
            if (cacheEnabled) {
                saveRateToCache(fromSymbol, toSymbol, rate);
            }

            return result;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取汇率失败: {} -> {}", fromSymbol, toSymbol, e);
            throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, e.getMessage());
        }
    }

    /**
     * 批量获取汇率
     * @param fromSymbol 源币种
     * @param toSymbols 目标币种列表
     * @return 汇率映射表
     */
    public Map<String, RateResult> getRates(String fromSymbol, List<String> toSymbols) {
        Map<String, RateResult> results = new HashMap<>();
        
        try {
            fromSymbol = fromSymbol.toUpperCase();
            
            // 获取汇率
            Map<String, BigDecimal> rates = exchangeRateProvider.getRates(fromSymbol, toSymbols);
            
            // 转换为结果对象
            for (Map.Entry<String, BigDecimal> entry : rates.entrySet()) {
                String toSymbol = entry.getKey();
                BigDecimal rate = entry.getValue();
                
                RateResult result = RateResult.of(fromSymbol, toSymbol, rate,
                        exchangeRateProvider.getProviderName());
                results.put(toSymbol, result);
                
                // 存入缓存
                if (cacheEnabled) {
                    saveRateToCache(fromSymbol, toSymbol, rate);
                }
            }
            
            return results;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("批量获取汇率失败", e);
            throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, e.getMessage());
        }
    }

    /**
     * 币种转换
     * @param fromSymbol 源币种
     * @param toSymbol 目标币种
     * @param amount 金额
     * @return 转换后的金额
     */
    public BigDecimal convert(String fromSymbol, String toSymbol, BigDecimal amount) {
        try {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "金额不能为空或负数");
            }

            // 获取汇率
            RateResult rateResult = getRate(fromSymbol, toSymbol);
            BigDecimal rate = rateResult.getRate();

            // 计算转换后的金额
            BigDecimal convertedAmount = amount.multiply(rate)
                    .setScale(8, RoundingMode.HALF_UP);

            log.info("币种转换: {} {} -> {} {} (汇率: {})",
                    amount, fromSymbol, convertedAmount, toSymbol, rate);

            return convertedAmount;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("币种转换失败", e);
            throw new BusinessException(ResponseCodeEnum.RATE_CONVERSION_FAILED, e.getMessage());
        }
    }

    /**
     * 获取钱包总资产估值（按指定法币）
     * @param assets 资产列表 Map<币种, 数量>
     * @param targetCurrency 目标法币
     * @return 总估值
     */
    public BigDecimal getTotalValue(Map<String, BigDecimal> assets, String targetCurrency) {
        try {
            BigDecimal totalValue = BigDecimal.ZERO;
            
            for (Map.Entry<String, BigDecimal> entry : assets.entrySet()) {
                String symbol = entry.getKey();
                BigDecimal amount = entry.getValue();
                
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal value = convert(symbol, targetCurrency, amount);
                    totalValue = totalValue.add(value);
                }
            }
            
            return totalValue.setScale(2, RoundingMode.HALF_UP);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("计算总资产估值失败", e);
            throw new BusinessException(ResponseCodeEnum.RATE_CONVERSION_FAILED, e.getMessage());
        }
    }

    /**
     * 从缓存获取汇率
     */
    private RateResult getRateFromCache(String fromSymbol, String toSymbol) {
        try {
            String cacheKey = buildCacheKey(fromSymbol, toSymbol);
            BigDecimal rate = (BigDecimal) redisTemplate.opsForValue().get(cacheKey);
            
            if (rate != null) {
                return RateResult.ofCache(fromSymbol, toSymbol, rate,
                        exchangeRateProvider.getProviderName());
            }
            
            return null;
            
        } catch (Exception e) {
            log.warn("从缓存获取汇率失败", e);
            return null;
        }
    }

    /**
     * 保存汇率到缓存
     */
    private void saveRateToCache(String fromSymbol, String toSymbol, BigDecimal rate) {
        try {
            String cacheKey = buildCacheKey(fromSymbol, toSymbol);
            redisTemplate.opsForValue().set(cacheKey, rate, cacheTtl, TimeUnit.SECONDS);
            log.debug("保存汇率到缓存: {} = {}, TTL={}秒", cacheKey, rate, cacheTtl);
        } catch (Exception e) {
            log.warn("保存汇率到缓存失败", e);
        }
    }

    /**
     * 构建缓存key
     */
    private String buildCacheKey(String fromSymbol, String toSymbol) {
        return RATE_CACHE_PREFIX + fromSymbol + ":" + toSymbol;
    }

    /**
     * 清除汇率缓存
     */
    public void clearCache() {
        try {
            redisTemplate.keys(RATE_CACHE_PREFIX + "*")
                    .forEach(key -> redisTemplate.delete(key));
            log.info("清除汇率缓存成功");
        } catch (Exception e) {
            log.error("清除汇率缓存失败", e);
            throw new BusinessException(ResponseCodeEnum.RATE_CACHE_ERROR, e.getMessage());
        }
    }

    /**
     * 清除指定币种对的缓存
     */
    public void clearCache(String fromSymbol, String toSymbol) {
        try {
            String cacheKey = buildCacheKey(fromSymbol.toUpperCase(), toSymbol.toUpperCase());
            redisTemplate.delete(cacheKey);
            log.info("清除缓存: {}", cacheKey);
        } catch (Exception e) {
            log.error("清除缓存失败", e);
        }
    }

    /**
     * 检查提供商是否可用
     */
    public boolean isProviderAvailable() {
        return exchangeRateProvider.isAvailable();
    }

    /**
     * 获取提供商名称
     */
    public String getProviderName() {
        return exchangeRateProvider.getProviderName();
    }
}

