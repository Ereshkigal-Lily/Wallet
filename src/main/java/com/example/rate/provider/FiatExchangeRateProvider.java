package com.example.rate.provider;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 法币汇率提供商
 * 使用 CurrencyAPI 获取法币间汇率
 * API 文档: https://currencyapi.com/docs
 */
@Slf4j
@Component
public class FiatExchangeRateProvider {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Value("${exchange.rate.fiat.api-url:https://api.currencyapi.com/v3/latest}")
    private String apiUrl;
    
    @Value("${exchange.rate.fiat.api-key:}")
    private String apiKey;
    
    @Value("${exchange.rate.fiat.timeout:10}")
    private int timeout;
    
    @Value("${exchange.rate.fiat.cache-enabled:true}")
    private boolean cacheEnabled;
    
    @Value("${exchange.rate.fiat.cache-ttl:3600}")
    private long cacheTtl;  // 默认1小时
    
    private static final String FIAT_RATE_CACHE_PREFIX = "fiat:rate:";
    
    // 支持的法币列表
    private static final Map<String, String> SUPPORTED_FIAT = new HashMap<>();
    
    static {
        SUPPORTED_FIAT.put("USD", "美元");
        SUPPORTED_FIAT.put("CNY", "人民币");
        SUPPORTED_FIAT.put("EUR", "欧元");
        SUPPORTED_FIAT.put("JPY", "日元");
        SUPPORTED_FIAT.put("GBP", "英镑");
        SUPPORTED_FIAT.put("KRW", "韩元");
        SUPPORTED_FIAT.put("HKD", "港币");
        SUPPORTED_FIAT.put("AUD", "澳元");
        SUPPORTED_FIAT.put("CAD", "加元");
        SUPPORTED_FIAT.put("SGD", "新加坡元");
        SUPPORTED_FIAT.put("CHF", "瑞士法郎");
        SUPPORTED_FIAT.put("SEK", "瑞典克朗");
        SUPPORTED_FIAT.put("NZD", "新西兰元");
    }
    
    public FiatExchangeRateProvider(
            WebClient.Builder webClientBuilder, 
            ObjectMapper objectMapper,
            RedisTemplate<String, Object> redisTemplate) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * 获取法币汇率
     * @param baseCurrency 基础货币（如 USD）
     * @param targetCurrency 目标货币（如 CNY）
     * @return 汇率
     */
    public BigDecimal getFiatRate(String baseCurrency, String targetCurrency) {
        try {
            baseCurrency = baseCurrency.toUpperCase();
            targetCurrency = targetCurrency.toUpperCase();
            
            log.info("获取法币汇率: {} -> {}", baseCurrency, targetCurrency);
            
            // 验证货币代码
            validateCurrency(baseCurrency);
            validateCurrency(targetCurrency);
            
            // 如果相同货币，直接返回1
            if (baseCurrency.equals(targetCurrency)) {
                return BigDecimal.ONE;
            }
            
            // 尝试从缓存获取
            if (cacheEnabled) {
                BigDecimal cachedRate = getRateFromCache(baseCurrency, targetCurrency);
                if (cachedRate != null) {
                    log.info("从缓存获取法币汇率: {} -> {} = {}", baseCurrency, targetCurrency, cachedRate);
                    return cachedRate;
                }
            }
            
            // 从 API 获取汇率
            BigDecimal rate = fetchRateFromAPI(baseCurrency, targetCurrency);
            
            // 存入缓存
            if (cacheEnabled && rate != null) {
                saveRateToCache(baseCurrency, targetCurrency, rate);
            }
            
            log.info("获取法币汇率成功: {} -> {} = {}", baseCurrency, targetCurrency, rate);
            return rate;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取法币汇率失败: {} -> {}", baseCurrency, targetCurrency, e);
            throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, 
                    "获取法币汇率失败: " + e.getMessage());
        }
    }
    
    /**
     * 从 CurrencyAPI 获取汇率
     */
    private BigDecimal fetchRateFromAPI(String baseCurrency, String targetCurrency) {
        try {
            // 构建请求 URL
            // 示例: https://api.currencyapi.com/v3/latest?apikey=YOUR_KEY&base_currency=USD&currencies=CNY
            String url = String.format("%s?base_currency=%s&currencies=%s", 
                    apiUrl, baseCurrency, targetCurrency);
            
            // 如果配置了 API Key，添加到请求中
            if (apiKey != null && !apiKey.isEmpty()) {
                url += "&apikey=" + apiKey;
            }
            
            log.debug("请求 CurrencyAPI: {}", url.replace(apiKey, "***"));
            
            // 发起 HTTP 请求
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();
            
            // 解析响应
            return parseRateFromResponse(response, targetCurrency);
            
        } catch (Exception e) {
            log.error("从 CurrencyAPI 获取汇率失败", e);
            throw new RuntimeException("API 请求失败", e);
        }
    }
    
    /**
     * 解析 API 响应
     */
    private BigDecimal parseRateFromResponse(String response, String targetCurrency) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            
            // CurrencyAPI 响应格式:
            // {
            //   "data": {
            //     "CNY": {
            //       "code": "CNY",
            //       "value": 7.2456
            //     }
            //   }
            // }
            
            JsonNode dataNode = rootNode.get("data");
            if (dataNode == null) {
                throw new RuntimeException("API 响应格式错误: 缺少 data 字段");
            }
            
            JsonNode currencyNode = dataNode.get(targetCurrency);
            if (currencyNode == null) {
                throw new RuntimeException("未找到目标货币汇率: " + targetCurrency);
            }
            
            JsonNode valueNode = currencyNode.get("value");
            if (valueNode == null) {
                throw new RuntimeException("汇率数据格式错误");
            }
            
            return valueNode.decimalValue();
            
        } catch (Exception e) {
            log.error("解析 API 响应失败: {}", response, e);
            throw new RuntimeException("解析响应失败", e);
        }
    }
    
    /**
     * 验证货币代码
     */
    private void validateCurrency(String currency) {
        if (!SUPPORTED_FIAT.containsKey(currency)) {
            throw new BusinessException(ResponseCodeEnum.CURRENCY_NOT_SUPPORTED, 
                    "不支持的法币: " + currency);
        }
    }
    
    /**
     * 从缓存获取汇率
     */
    private BigDecimal getRateFromCache(String baseCurrency, String targetCurrency) {
        try {
            String cacheKey = buildCacheKey(baseCurrency, targetCurrency);
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached instanceof BigDecimal) {
                return (BigDecimal) cached;
            }
            return null;
        } catch (Exception e) {
            log.warn("从缓存获取法币汇率失败", e);
            return null;
        }
    }
    
    /**
     * 保存汇率到缓存
     */
    private void saveRateToCache(String baseCurrency, String targetCurrency, BigDecimal rate) {
        try {
            String cacheKey = buildCacheKey(baseCurrency, targetCurrency);
            redisTemplate.opsForValue().set(cacheKey, rate, cacheTtl, TimeUnit.SECONDS);
            log.debug("保存法币汇率到缓存: {} = {}, TTL={}秒", cacheKey, rate, cacheTtl);
        } catch (Exception e) {
            log.warn("保存法币汇率到缓存失败", e);
        }
    }
    
    /**
     * 构建缓存键
     */
    private String buildCacheKey(String baseCurrency, String targetCurrency) {
        return FIAT_RATE_CACHE_PREFIX + baseCurrency + ":" + targetCurrency;
    }
    
    /**
     * 清除缓存
     */
    public void clearCache() {
        try {
            redisTemplate.keys(FIAT_RATE_CACHE_PREFIX + "*")
                    .forEach(key -> redisTemplate.delete(key));
            log.info("清除法币汇率缓存成功");
        } catch (Exception e) {
            log.error("清除法币汇率缓存失败", e);
        }
    }
    
    /**
     * 获取 CNY/USD 汇率
     */
    public BigDecimal getCnyToUsdRate() {
        return getFiatRate("USD", "CNY");
    }
    
    /**
     * 获取 USD/CNY 汇率（反向）
     */
    public BigDecimal getUsdToCnyRate() {
        BigDecimal cnyToUsd = getFiatRate("USD", "CNY");
        return BigDecimal.ONE.divide(cnyToUsd, 8, RoundingMode.HALF_UP);
    }
    
    /**
     * 货币转换
     */
    public BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "金额不能为空或负数");
        }
        
        BigDecimal rate = getFiatRate(fromCurrency, toCurrency);
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * 批量获取汇率
     */
    public Map<String, BigDecimal> getRates(String baseCurrency, String... targetCurrencies) {
        Map<String, BigDecimal> rates = new HashMap<>();
        for (String targetCurrency : targetCurrencies) {
            try {
                BigDecimal rate = getFiatRate(baseCurrency, targetCurrency);
                rates.put(targetCurrency, rate);
            } catch (Exception e) {
                log.error("获取汇率失败: {} -> {}", baseCurrency, targetCurrency, e);
            }
        }
        return rates;
    }
    
    /**
     * 获取支持的法币列表
     */
    public Map<String, String> getSupportedCurrencies() {
        return new HashMap<>(SUPPORTED_FIAT);
    }
    
    /**
     * 检查服务是否可用
     */
    public boolean isAvailable() {
        try {
            // 测试获取 USD 到 CNY 的汇率
            BigDecimal rate = getFiatRate("USD", "CNY");
            return rate != null && rate.compareTo(BigDecimal.ZERO) > 0;
        } catch (Exception e) {
            log.warn("法币汇率服务不可用", e);
            return false;
        }
    }
}

