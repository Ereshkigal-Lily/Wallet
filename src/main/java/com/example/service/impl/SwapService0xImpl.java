package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.service.SwapService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.*;

/**
 * 代币兑换服务实现类 - 使用 0x Protocol
 * 对接 0x DEX 聚合器 API v2
 * 
 * 通过 @ConditionalOnProperty 注解控制是否启用
 * 当 swap.aggregator=0x 时启用此实现
 */
@Slf4j
@Service
@Primary
@ConditionalOnProperty(
    name = "swap.aggregator",
    havingValue = "0x",
    matchIfMissing = true  // 默认启用（当配置不存在时）
)
public class SwapService0xImpl implements SwapService {

    @Value("${third-party.0x.api-url:https://api.0x.org}")
    private String zeroXApiUrl;

    @Value("${third-party.0x.api-key:}")
    private String zeroXApiKey;

    @Value("${third-party.0x.timeout:10000}")
    private int timeout;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @PostConstruct
    public void init() {
        log.info("========================================");
        log.info("启用 DEX 聚合器: 0x Protocol");
        log.info("API URL: {}", zeroXApiUrl);
        log.info("API Key 已配置: {}", zeroXApiKey != null && !zeroXApiKey.isEmpty() ? "是" : "否");
        log.info("========================================");
    }
    
    // 链ID映射
    private static final Map<String, String> CHAIN_ID_MAP = new HashMap<>() {{
        put("ETH", "1");
        put("BSC", "56");
        put("Polygon", "137");
        put("Arbitrum", "42161");
        put("Optimism", "10");
        put("Avalanche", "43114");
        put("Base", "8453");
    }};

    // AllowanceHolder 合约地址（Cancun 硬分叉链）
    private static final String ALLOWANCE_HOLDER_CANCUN = "0x0000000000001fF3684f28c67538d4D072C22734";
    private static final String ALLOWANCE_HOLDER_SHANGHAI = "0x0000000000005E88410CcDFaDe4a5EfaE4b49562";

    @Override
    public Map<String, Object> getSwapQuote(String chainType, String fromToken, String toToken, String amount) {
        log.info("获取 0x 兑换报价: chainType={}, fromToken={}, toToken={}, amount={}",
                chainType, fromToken, toToken, amount);

        try {
            String chainId = getChainId(chainType);

            // 构建请求 URL（使用 AllowanceHolder Price 端点）
            String url = UriComponentsBuilder.fromHttpUrl(zeroXApiUrl + "/swap/allowance-holder/price")
                    .queryParam("chainId", chainId)
                    .queryParam("sellToken", fromToken)
                    .queryParam("buyToken", toToken)
                    .queryParam("sellAmount", amount)
                    .toUriString();

            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取 0x 兑换报价失败");
            }

            // 解析并转换为标准格式
            Map<String, Object> quote = convert0xPriceToStandard(response.getBody());

            log.info("获取 0x 兑换报价成功: from={}, to={}, buyAmount={}",
                    fromToken, toToken, quote.get("toTokenAmount"));

            return quote;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取 0x 兑换报价失败: {} -> {} - {}", fromToken, toToken, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "获取兑换报价失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> buildSwapTransaction(String chainType, String fromToken, String toToken,
                                                    String amount, String fromAddress, String slippage) {
        log.info("构建 0x 兑换交易: chainType={}, fromToken={}, toToken={}, amount={}, fromAddress={}, slippage={}",
                chainType, fromToken, toToken, amount, fromAddress, slippage);

        try {
            String chainId = getChainId(chainType);

            // 将滑点从百分比转换为基点（bps）
            // slippage = 1% => 100 bps
            String slippageBps = String.valueOf((int) (Double.parseDouble(slippage) * 100));

            // 构建请求 URL（使用 AllowanceHolder Quote 端点）
            String url = UriComponentsBuilder.fromHttpUrl(zeroXApiUrl + "/swap/allowance-holder/quote")
                    .queryParam("chainId", chainId)
                    .queryParam("sellToken", fromToken)
                    .queryParam("buyToken", toToken)
                    .queryParam("sellAmount", amount)
                    .queryParam("taker", fromAddress)
                    .queryParam("slippageBps", slippageBps)
                    .toUriString();

            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "构建 0x 兑换交易失败");
            }

            // 解析并转换为标准格式
            Map<String, Object> swapTx = convert0xQuoteToStandard(response.getBody(), chainType);

            log.info("构建 0x 兑换交易成功: from={}, to={}, buyAmount={}",
                    fromToken, toToken, swapTx.get("toTokenAmount"));

            return swapTx;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("构建 0x 兑换交易失败: {} -> {} - {}", fromToken, toToken, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "构建兑换交易失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getSupportedTokens(String chainType) {
        log.info("获取 0x 支持的代币列表: chainType={}", chainType);

        try {
            // 0x API 不提供代币列表端点，返回常用代币
            Map<String, Object> result = new HashMap<>();
            List<Map<String, Object>> tokens = getDefaultTokenList(chainType);

            result.put("tokens", tokens);
            result.put("count", tokens.size());
            result.put("chainType", chainType);
            result.put("provider", "0x Protocol");

            log.info("获取 0x 支持的代币列表成功: chainType={}, count={}", chainType, tokens.size());

            return result;

        } catch (Exception e) {
            log.error("获取 0x 支持的代币列表失败: chainType={} - {}", chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "获取支持的代币列表失败: " + e.getMessage());
        }
    }

    /**
     * 创建请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 0x API v2 必需的请求头
        if (zeroXApiKey != null && !zeroXApiKey.isEmpty()) {
            headers.set("0x-api-key", zeroXApiKey);
        }
        headers.set("0x-version", "v2");

        return headers;
    }

    /**
     * 转换 0x Price 响应为标准格式
     */
    private Map<String, Object> convert0xPriceToStandard(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);

        Map<String, Object> quote = new HashMap<>();

        // 基本信息
        quote.put("fromToken", root.path("sellToken").asText());
        quote.put("toToken", root.path("buyToken").asText());
        quote.put("fromTokenAmount", root.path("sellAmount").asText());
        quote.put("toTokenAmount", root.path("buyAmount").asText());

        // 计算汇率
        BigDecimal sellAmount = new BigDecimal(root.path("sellAmount").asText());
        BigDecimal buyAmount = new BigDecimal(root.path("buyAmount").asText());
        BigDecimal exchangeRate = buyAmount.divide(sellAmount, 18, BigDecimal.ROUND_HALF_UP);
        quote.put("exchangeRate", exchangeRate.toPlainString());

        // Gas 估算
        quote.put("estimatedGas", root.path("gas").asText());

        // 计算 Gas 费用（USD）
        String gasPrice = root.path("gasPrice").asText();
        String gas = root.path("gas").asText();
        if (!gasPrice.isEmpty() && !gas.isEmpty()) {
            BigDecimal gasCost = new BigDecimal(gasPrice).multiply(new BigDecimal(gas));
            BigDecimal gasCostEth = gasCost.divide(new BigDecimal("1000000000000000000"), 8, BigDecimal.ROUND_HALF_UP);
            // 假设 ETH 价格为 3000 USD（实际应该从汇率服务获取）
            BigDecimal gasCostUSD = gasCostEth.multiply(new BigDecimal("3000"));
            quote.put("estimatedGasUSD", gasCostUSD.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString());
        }

        // 授权信息
        if (root.has("allowanceTarget")) {
            quote.put("allowanceTarget", root.path("allowanceTarget").asText());
        } else {
            quote.put("allowanceTarget", ALLOWANCE_HOLDER_CANCUN);
        }

        // 流动性可用性
        quote.put("liquidityAvailable", root.path("liquidityAvailable").asBoolean(true));

        // 问题检查
        if (root.has("issues")) {
            JsonNode issues = root.path("issues");
            Map<String, Object> issuesMap = new HashMap<>();

            if (issues.has("allowance") && !issues.path("allowance").isNull()) {
                issuesMap.put("allowance", objectMapper.convertValue(issues.path("allowance"), Map.class));
            }
            if (issues.has("balance") && !issues.path("balance").isNull()) {
                issuesMap.put("balance", objectMapper.convertValue(issues.path("balance"), Map.class));
            }

            quote.put("issues", issuesMap);
        }

        // 路由信息
        if (root.has("route")) {
            quote.put("route", objectMapper.convertValue(root.path("route"), Map.class));
        }

        // 费用信息
        if (root.has("fees")) {
            quote.put("fees", objectMapper.convertValue(root.path("fees"), Map.class));
        }

        // 0x 特有字段
        quote.put("provider", "0x Protocol");
        if (root.has("zid")) {
            quote.put("zid", root.path("zid").asText());
        }

        return quote;
    }

    /**
     * 转换 0x Quote 响应为标准格式
     */
    private Map<String, Object> convert0xQuoteToStandard(String responseBody, String chainType) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);

        // 先获取 Price 信息
        Map<String, Object> swapTx = convert0xPriceToStandard(responseBody);

        // 添加交易信息
        swapTx.put("chainType", chainType);
        swapTx.put("fromAddress", root.path("transaction").path("from").asText(""));
        swapTx.put("protocol", "0x Protocol");

        // 交易数据
        if (root.has("transaction")) {
            JsonNode tx = root.path("transaction");

            Map<String, Object> transaction = new HashMap<>();
            transaction.put("to", tx.path("to").asText());
            transaction.put("data", tx.path("data").asText());
            transaction.put("value", tx.path("value").asText());
            transaction.put("gas", tx.path("gas").asText());
            transaction.put("gasPrice", tx.path("gasPrice").asText());

            swapTx.put("transaction", transaction);

            // 为了保持与原有格式兼容，也在顶层添加这些字段
            swapTx.put("to", tx.path("to").asText());
            swapTx.put("data", tx.path("data").asText());
            swapTx.put("value", tx.path("value").asText());
            swapTx.put("gas", tx.path("gas").asText());
            swapTx.put("gasPrice", tx.path("gasPrice").asText());
        }

        return swapTx;
    }

    /**
     * 获取链ID
     */
    private String getChainId(String chainType) {
        String chainId = CHAIN_ID_MAP.get(chainType);
        if (chainId == null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_SUPPORTED,
                    "不支持的区块链: " + chainType);
        }
        return chainId;
    }

    /**
     * 获取默认代币列表（0x 不提供代币列表 API）
     */
    private List<Map<String, Object>> getDefaultTokenList(String chainType) {
        List<Map<String, Object>> tokens = new ArrayList<>();

        // 根据链类型返回常用代币
        if ("ETH".equals(chainType)) {
            tokens.add(createTokenInfo("ETH", "0xEeeeeEeeeEeEeeEeEeEeeEEEeeeeEeeeeeeeEEeE", "Ethereum", 18));
            tokens.add(createTokenInfo("USDT", "0xdAC17F958D2ee523a2206206994597C13D831ec7", "Tether USD", 6));
            tokens.add(createTokenInfo("USDC", "0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48", "USD Coin", 6));
            tokens.add(createTokenInfo("DAI", "0x6B175474E89094C44Da98b954EedeAC495271d0F", "Dai Stablecoin", 18));
            tokens.add(createTokenInfo("WETH", "0xC02aaA39b223FE8D0A0e5C4F27eAD9083C756Cc2", "Wrapped Ether", 18));
            tokens.add(createTokenInfo("WBTC", "0x2260FAC5E5542a773Aa44fBCfeDf7C193bc2C599", "Wrapped BTC", 8));
            tokens.add(createTokenInfo("UNI", "0x1f9840a85d5aF5bf1D1762F925BDADdC4201F984", "Uniswap", 18));
            tokens.add(createTokenInfo("LINK", "0x514910771AF9Ca656af840dff83E8264EcF986CA", "Chainlink", 18));
        } else if ("BSC".equals(chainType)) {
            tokens.add(createTokenInfo("BNB", "0xEeeeeEeeeEeEeeEeEeEeeEEEeeeeEeeeeeeeEEeE", "BNB", 18));
            tokens.add(createTokenInfo("USDT", "0x55d398326f99059fF775485246999027B3197955", "Tether USD", 18));
            tokens.add(createTokenInfo("USDC", "0x8AC76a51cc950d9822D68b83fE1Ad97B32Cd580d", "USD Coin", 18));
            tokens.add(createTokenInfo("BUSD", "0xe9e7CEA3DedcA5984780Bafc599bD69ADd087D56", "Binance USD", 18));
        } else if ("Polygon".equals(chainType)) {
            tokens.add(createTokenInfo("MATIC", "0xEeeeeEeeeEeEeeEeEeEeeEEEeeeeEeeeeeeeEEeE", "Polygon", 18));
            tokens.add(createTokenInfo("USDT", "0xc2132D05D31c914a87C6611C10748AEb04B58e8F", "Tether USD", 6));
            tokens.add(createTokenInfo("USDC", "0x2791Bca1f2de4661ED88A30C99A7a9449Aa84174", "USD Coin", 6));
            tokens.add(createTokenInfo("DAI", "0x8f3Cf7ad23Cd3CaDbD9735AFf958023239c6A063", "Dai Stablecoin", 18));
        }

        return tokens;
    }

    /**
     * 创建代币信息
     */
    private Map<String, Object> createTokenInfo(String symbol, String address, String name, int decimals) {
        Map<String, Object> token = new HashMap<>();
        token.put("symbol", symbol);
        token.put("address", address);
        token.put("name", name);
        token.put("decimals", decimals);
        return token;
    }
}

