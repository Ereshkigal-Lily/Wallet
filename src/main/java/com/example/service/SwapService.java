package com.example.service;

import java.util.Map;

/**
 * 代币兑换服务接口（对接 DEX 聚合器）
 */
public interface SwapService {
    
    /**
     * 获取兑换报价
     * @param chainType 链类型
     * @param fromToken 源代币地址
     * @param toToken 目标代币地址
     * @param amount 兑换金额
     * @return 报价信息
     */
    Map<String, Object> getSwapQuote(String chainType, String fromToken, String toToken, String amount);
    
    /**
     * 构建兑换交易
     * @param chainType 链类型
     * @param fromToken 源代币地址
     * @param toToken 目标代币地址
     * @param amount 兑换金额
     * @param fromAddress 发起地址
     * @param slippage 滑点容忍度（%）
     * @return 交易数据
     */
    Map<String, Object> buildSwapTransaction(String chainType, String fromToken, String toToken, 
                                             String amount, String fromAddress, String slippage);
    
    /**
     * 获取支持的代币列表
     * @param chainType 链类型
     * @return 代币列表
     */
    Map<String, Object> getSupportedTokens(String chainType);
}

