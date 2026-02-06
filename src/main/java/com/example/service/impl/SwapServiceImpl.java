package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.service.SwapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

/**
 * 代币兑换服务实现类 - 使用 1inch
 * 对接 1inch 聚合器
 * 
 * 通过 @ConditionalOnProperty 注解控制是否启用
 * 当 swap.aggregator=1inch 时启用此实现
 */
@Slf4j
@Service
@ConditionalOnProperty(
    name = "swap.aggregator",
    havingValue = "1inch"
)
public class SwapServiceImpl implements SwapService {
    
    @Value("${third-party.oneinch.api-url}")
    private String oneInchApiUrl;
    
    @Value("${third-party.oneinch.api-key:}")
    private String oneInchApiKey;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @PostConstruct
    public void init() {
        log.info("========================================");
        log.info("启用 DEX 聚合器: 1inch");
        log.info("========================================");
    }
    
    // 链ID映射
    private static final Map<String, String> CHAIN_ID_MAP = new HashMap<>() {{
        put("ETH", "1");
        put("BSC", "56");
        put("Polygon", "137");
        put("Arbitrum", "42161");
        put("Optimism", "10");
    }};
    
    @Override
    @Cacheable(value = "swapQuote", key = "#chainType + '_' + #fromToken + '_' + #toToken + '_' + #amount")
    public Map<String, Object> getSwapQuote(String chainType, String fromToken, String toToken, String amount) {
        log.info("获取兑换报价: chainType={}, fromToken={}, toToken={}, amount={}", 
                chainType, fromToken, toToken, amount);
        
        try {
            String chainId = getChainId(chainType);
            String url = String.format(
                    "%s/%s/quote?src=%s&dst=%s&amount=%s",
                    oneInchApiUrl, chainId, fromToken, toToken, amount
            );
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = 
                    (ResponseEntity<Map<String, Object>>) (Object) restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            return response.getBody();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取兑换报价失败: {} -> {} - {}", fromToken, toToken, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取兑换报价失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> buildSwapTransaction(String chainType, String fromToken, String toToken, 
                                                    String amount, String fromAddress, String slippage) {
        log.info("构建兑换交易: chainType={}, fromToken={}, toToken={}, amount={}, fromAddress={}, slippage={}", 
                chainType, fromToken, toToken, amount, fromAddress, slippage);
        
        try {
            String chainId = getChainId(chainType);
            String url = String.format(
                    "%s/%s/swap?src=%s&dst=%s&amount=%s&from=%s&slippage=%s&disableEstimate=true",
                    oneInchApiUrl, chainId, fromToken, toToken, amount, fromAddress, slippage
            );
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = 
                    (ResponseEntity<Map<String, Object>>) (Object) restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            return response.getBody();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("构建兑换交易失败: {} -> {} - {}", fromToken, toToken, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "构建兑换交易失败: " + e.getMessage());
        }
    }
    
    @Override
    @Cacheable(value = "supportedTokens", key = "#chainType")
    public Map<String, Object> getSupportedTokens(String chainType) {
        log.info("获取支持的代币列表: chainType={}", chainType);
        
        try {
            String chainId = getChainId(chainType);
            String url = String.format("%s/%s/tokens", oneInchApiUrl, chainId);
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = 
                    (ResponseEntity<Map<String, Object>>) (Object) restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            return response.getBody();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取支持的代币列表失败: chainType={} - {}", chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取支持的代币列表失败");
        }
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
     * 创建请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        if (oneInchApiKey != null && !oneInchApiKey.isEmpty()) {
            headers.set("Authorization", "Bearer " + oneInchApiKey);
        }
        
        return headers;
    }
}

