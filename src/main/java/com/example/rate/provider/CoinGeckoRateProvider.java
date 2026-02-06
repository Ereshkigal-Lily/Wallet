package com.example.rate.provider;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
// import org.springframework.web.reactive.function.client.WebClient;  // 注释：使用模拟数据，不需要 WebClient
// import org.springframework.web.reactive.function.client.WebClientResponseException;  // 注释：使用模拟数据

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CoinGecko 汇率提供商实现
 * 使用 CoinGecko 免费 API 获取加密货币汇率
 */
@Slf4j
@Component
public class CoinGeckoRateProvider implements ExchangeRateProvider {

    // 注释：使用模拟数据，不需要 WebClient
    // private final WebClient webClient;
    // private final ObjectMapper objectMapper;

    // 注释：使用模拟数据，不需要 API URL 和超时配置
    // @Value("${exchange.rate.coingecko.api-url:https://api.coingecko.com/api/v3}")
    // private String apiUrl;

    // @Value("${exchange.rate.coingecko.timeout:10}")
    // private int timeout;

    // CoinGecko 币种ID映射
    private static final Map<String, String> SYMBOL_TO_ID_MAP = new HashMap<>();

    static {
        // 主流币种映射
        SYMBOL_TO_ID_MAP.put("BTC", "bitcoin");
        SYMBOL_TO_ID_MAP.put("ETH", "ethereum");
        SYMBOL_TO_ID_MAP.put("USDT", "tether");
        SYMBOL_TO_ID_MAP.put("USDC", "usd-coin");
        SYMBOL_TO_ID_MAP.put("BNB", "binancecoin");
        SYMBOL_TO_ID_MAP.put("XRP", "ripple");
        SYMBOL_TO_ID_MAP.put("ADA", "cardano");
        SYMBOL_TO_ID_MAP.put("DOGE", "dogecoin");
        SYMBOL_TO_ID_MAP.put("SOL", "solana");
        SYMBOL_TO_ID_MAP.put("TRX", "tron");
        SYMBOL_TO_ID_MAP.put("MATIC", "matic-network");
        SYMBOL_TO_ID_MAP.put("DOT", "polkadot");
        SYMBOL_TO_ID_MAP.put("DAI", "dai");
        SYMBOL_TO_ID_MAP.put("SHIB", "shiba-inu");
        SYMBOL_TO_ID_MAP.put("AVAX", "avalanche-2");
        SYMBOL_TO_ID_MAP.put("LINK", "chainlink");
        SYMBOL_TO_ID_MAP.put("UNI", "uniswap");
        SYMBOL_TO_ID_MAP.put("ATOM", "cosmos");
        SYMBOL_TO_ID_MAP.put("LTC", "litecoin");
        SYMBOL_TO_ID_MAP.put("BCH", "bitcoin-cash");
    }

    // 法币符号（CoinGecko 支持的法币）
    private static final Map<String, String> FIAT_SYMBOLS = new HashMap<>();

    static {
        FIAT_SYMBOLS.put("USD", "usd");
        FIAT_SYMBOLS.put("CNY", "cny");
        FIAT_SYMBOLS.put("EUR", "eur");
        FIAT_SYMBOLS.put("JPY", "jpy");
        FIAT_SYMBOLS.put("GBP", "gbp");
        FIAT_SYMBOLS.put("KRW", "krw");
        FIAT_SYMBOLS.put("HKD", "hkd");
        FIAT_SYMBOLS.put("AUD", "aud");
        FIAT_SYMBOLS.put("CAD", "cad");
    }

    // 注释：使用模拟数据，不需要注入 WebClient 和 ObjectMapper
    // public CoinGeckoRateProvider(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
    //     this.webClient = webClientBuilder.build();
    //     this.objectMapper = objectMapper;
    // }
    
    public CoinGeckoRateProvider() {
        log.info("========== 初始化 CoinGeckoRateProvider 模拟数据模式 ==========");
    }

    @Override
    public BigDecimal getRate(String fromSymbol, String toSymbol) {
        log.info("[模拟数据] 获取汇率: {} -> {}", fromSymbol, toSymbol);
        
        try {
            // 注释：使用模拟数据，不调用外部 API
            // // 转换为 CoinGecko ID
            // String coinId = getCoinId(fromSymbol);
            // String targetCurrency = getTargetCurrency(toSymbol);
            //
            // // 构建请求URL
            // String url = String.format("%s/simple/price?ids=%s&vs_currencies=%s",
            //         apiUrl, coinId, targetCurrency);
            //
            // // 发起HTTP请求
            // String response = webClient.get()
            //         .uri(url)
            //         .retrieve()
            //         .bodyToMono(String.class)
            //         .timeout(Duration.ofSeconds(timeout))
            //         .block();
            //
            // // 解析响应
            // BigDecimal rate = parseRate(response, coinId, targetCurrency);

            // 使用模拟汇率数据
            BigDecimal rate = getMockRate(fromSymbol, toSymbol);

            if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(ResponseCodeEnum.RATE_NOT_FOUND);
            }

            log.info("[模拟数据] 获取汇率成功: {} -> {} = {}", fromSymbol, toSymbol, rate);
            return rate;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[模拟数据] 获取汇率失败: {} -> {}", fromSymbol, toSymbol, e);
            throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, e.getMessage());
        }
    }

    @Override
    public Map<String, BigDecimal> getRates(String fromSymbol, List<String> toSymbols) {
        log.info("[模拟数据] 批量获取汇率: {} -> {}", fromSymbol, toSymbols);
        
        try {
            // 注释：使用模拟数据，不调用外部 API
            // String coinId = getCoinId(fromSymbol);
            // String targetCurrencies = toSymbols.stream()
            //         .map(this::getTargetCurrency)
            //         .collect(Collectors.joining(","));
            //
            // String url = String.format("%s/simple/price?ids=%s&vs_currencies=%s",
            //         apiUrl, coinId, targetCurrencies);
            //
            // String response = webClient.get()
            //         .uri(url)
            //         .retrieve()
            //         .bodyToMono(String.class)
            //         .timeout(Duration.ofSeconds(timeout))
            //         .block();
            //
            // // 解析多个汇率
            // Map<String, BigDecimal> rates = new HashMap<>();
            // JsonNode rootNode = objectMapper.readTree(response);
            // JsonNode coinNode = rootNode.get(coinId);
            //
            // if (coinNode != null) {
            //     for (String toSymbol : toSymbols) {
            //         String targetCurrency = getTargetCurrency(toSymbol);
            //         JsonNode rateNode = coinNode.get(targetCurrency);
            //         if (rateNode != null) {
            //             rates.put(toSymbol, rateNode.decimalValue());
            //         }
            //     }
            // }

            // 使用模拟汇率数据
            Map<String, BigDecimal> rates = new HashMap<>();
            for (String toSymbol : toSymbols) {
                BigDecimal rate = getMockRate(fromSymbol, toSymbol);
                rates.put(toSymbol, rate);
            }

            log.info("[模拟数据] 批量获取汇率成功: {} -> {} 个币种", fromSymbol, rates.size());
            return rates;

        } catch (Exception e) {
            log.error("[模拟数据] 批量获取汇率失败", e);
            throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, e.getMessage());
        }
    }

    @Override
    public String getProviderName() {
        return "CoinGecko";
    }

    @Override
    public boolean isAvailable() {
        // 注释：使用模拟数据，总是返回 true（模拟数据模式始终可用）
        // try {
        //     // 测试 API 是否可用
        //     String url = apiUrl + "/ping";
        //     String response = webClient.get()
        //             .uri(url)
        //             .retrieve()
        //             .bodyToMono(String.class)
        //             .timeout(Duration.ofSeconds(5))
        //             .block();
        //     return response != null && response.contains("gecko");
        // } catch (Exception e) {
        //     log.warn("CoinGecko API 不可用", e);
        //     return false;
        // }
        
        log.debug("[模拟数据] 汇率提供商状态检查: 可用（模拟数据模式）");
        return true;
    }

    /**
     * 获取 CoinGecko 币种ID
     */
    private String getCoinId(String symbol) {
        String coinId = SYMBOL_TO_ID_MAP.get(symbol.toUpperCase());
        if (coinId == null) {
            throw new BusinessException(ResponseCodeEnum.CURRENCY_NOT_SUPPORTED,
                    "不支持的币种: " + symbol);
        }
        return coinId;
    }

    /**
     * 获取目标货币符号（转为小写）
     */
    private String getTargetCurrency(String symbol) {
        String upperSymbol = symbol.toUpperCase();

        // 如果是法币，直接返回小写
        if (FIAT_SYMBOLS.containsKey(upperSymbol)) {
            return FIAT_SYMBOLS.get(upperSymbol);
        }

        // 如果是加密货币，也需要转换
        if (SYMBOL_TO_ID_MAP.containsKey(upperSymbol)) {
            return SYMBOL_TO_ID_MAP.get(upperSymbol);
        }

        throw new BusinessException(ResponseCodeEnum.CURRENCY_NOT_SUPPORTED,
                "不支持的目标币种: " + symbol);
    }

    /**
     * 解析汇率响应（注释：使用模拟数据，不需要解析响应）
     */
    // private BigDecimal parseRate(String response, String coinId, String targetCurrency) {
    //     try {
    //         JsonNode rootNode = objectMapper.readTree(response);
    //         JsonNode coinNode = rootNode.get(coinId);
    //         if (coinNode == null) {
    //             return null;
    //         }
    //         JsonNode rateNode = coinNode.get(targetCurrency);
    //         if (rateNode == null) {
    //             return null;
    //         }
    //         return rateNode.decimalValue();
    //     } catch (Exception e) {
    //         log.error("解析汇率响应失败", e);
    //         throw new BusinessException(ResponseCodeEnum.RATE_PROVIDER_ERROR, "解析响应失败");
    //     }
    // }
    
    /**
     * 获取模拟汇率（根据币种类型返回合理的汇率）
     */
    private BigDecimal getMockRate(String fromSymbol, String toSymbol) {
        // 模拟汇率表（基于常用代币的近似价格，以 USD 为单位）
        Map<String, BigDecimal> mockPrices = new HashMap<>();
        
        // 加密货币价格（以 USD 为单位）
        mockPrices.put("BTC", new BigDecimal("45000"));
        mockPrices.put("ETH", new BigDecimal("3000"));
        mockPrices.put("USDT", new BigDecimal("1"));
        mockPrices.put("USDC", new BigDecimal("1"));
        mockPrices.put("BNB", new BigDecimal("400"));
        mockPrices.put("XRP", new BigDecimal("0.6"));
        mockPrices.put("ADA", new BigDecimal("0.5"));
        mockPrices.put("DOGE", new BigDecimal("0.1"));
        mockPrices.put("SOL", new BigDecimal("100"));
        mockPrices.put("TRX", new BigDecimal("0.1"));
        mockPrices.put("MATIC", new BigDecimal("0.8"));
        mockPrices.put("DOT", new BigDecimal("6"));
        mockPrices.put("DAI", new BigDecimal("1"));
        mockPrices.put("SHIB", new BigDecimal("0.00001"));
        mockPrices.put("AVAX", new BigDecimal("30"));
        mockPrices.put("LINK", new BigDecimal("15"));
        mockPrices.put("UNI", new BigDecimal("6"));
        mockPrices.put("ATOM", new BigDecimal("10"));
        mockPrices.put("LTC", new BigDecimal("80"));
        mockPrices.put("BCH", new BigDecimal("250"));
        
        // 法币汇率（以 USD 为基准）
        mockPrices.put("USD", new BigDecimal("1"));
        mockPrices.put("CNY", new BigDecimal("0.14"));   // 1 CNY ≈ 0.14 USD (1 USD ≈ 7.14 CNY)
        mockPrices.put("EUR", new BigDecimal("1.1"));    // 1 EUR ≈ 1.1 USD
        mockPrices.put("JPY", new BigDecimal("0.0067")); // 1 JPY ≈ 0.0067 USD (1 USD ≈ 149 JPY)
        mockPrices.put("GBP", new BigDecimal("1.27"));   // 1 GBP ≈ 1.27 USD
        mockPrices.put("KRW", new BigDecimal("0.00076")); // 1 KRW ≈ 0.00076 USD (1 USD ≈ 1316 KRW)
        mockPrices.put("HKD", new BigDecimal("0.13"));   // 1 HKD ≈ 0.13 USD (1 USD ≈ 7.8 HKD)
        mockPrices.put("AUD", new BigDecimal("0.65"));   // 1 AUD ≈ 0.65 USD (1 USD ≈ 1.54 AUD)
        mockPrices.put("CAD", new BigDecimal("0.73"));   // 1 CAD ≈ 0.73 USD (1 USD ≈ 1.37 CAD)
        
        fromSymbol = fromSymbol.toUpperCase();
        toSymbol = toSymbol.toUpperCase();
        
        // 如果币种相同，返回 1
        if (fromSymbol.equals(toSymbol)) {
            return BigDecimal.ONE;
        }
        
        // 获取币种价格（如果不在列表中，默认使用 1.0）
        BigDecimal fromPrice = mockPrices.getOrDefault(fromSymbol, BigDecimal.ONE);
        BigDecimal toPrice = mockPrices.getOrDefault(toSymbol, BigDecimal.ONE);
        
        // 计算汇率：fromSymbol 相对于 toSymbol 的汇率
        // 例如：ETH -> USD = 3000 / 1 = 3000
        // 例如：ETH -> CNY = 3000 / 0.14 = 21428.57
        // 例如：USD -> CNY = 1 / 0.14 = 7.14
        return fromPrice.divide(toPrice, 8, RoundingMode.HALF_UP);
    }

    /**
     * 获取支持的币种列表
     */
    public static List<String> getSupportedCurrencies() {
        return SYMBOL_TO_ID_MAP.keySet().stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * 获取支持的法币列表
     */
    public static List<String> getSupportedFiatCurrencies() {
        return FIAT_SYMBOLS.keySet().stream()
                .sorted()
                .collect(Collectors.toList());
    }
}

