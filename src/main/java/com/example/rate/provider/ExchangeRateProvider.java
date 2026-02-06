package com.example.rate.provider;

import java.math.BigDecimal;

/**
 * 汇率提供商接口
 * 定义获取汇率的标准方法
 */
public interface ExchangeRateProvider {

    /**
     * 获取汇率
     * @param fromSymbol 源币种符号（如：BTC, ETH, USDT）
     * @param toSymbol 目标币种符号（如：USD, CNY）
     * @return 汇率值
     */
    BigDecimal getRate(String fromSymbol, String toSymbol);

    /**
     * 批量获取汇率
     * @param fromSymbol 源币种符号
     * @param toSymbols 目标币种符号列表
     * @return 汇率映射表
     */
    java.util.Map<String, BigDecimal> getRates(String fromSymbol, java.util.List<String> toSymbols);

    /**
     * 获取提供商名称
     * @return 提供商名称
     */
    String getProviderName();

    /**
     * 检查提供商是否可用
     * @return 是否可用
     */
    boolean isAvailable();
}

