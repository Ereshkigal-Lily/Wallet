package com.example.rate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 汇率结果模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RateResult {

    /**
     * 源币种
     */
    private String fromSymbol;

    /**
     * 目标币种
     */
    private String toSymbol;

    /**
     * 汇率值
     */
    private BigDecimal rate;

    /**
     * 提供商名称
     */
    private String provider;

    /**
     * 数据时间戳
     */
    private Date timestamp;

    /**
     * 是否来自缓存
     */
    private Boolean fromCache;

    /**
     * 创建汇率结果
     */
    public static RateResult of(String from, String to, BigDecimal rate, String provider) {
        return new RateResult(from, to, rate, provider, new Date(), false);
    }

    /**
     * 创建来自缓存的汇率结果
     */
    public static RateResult ofCache(String from, String to, BigDecimal rate, String provider) {
        return new RateResult(from, to, rate, provider, new Date(), true);
    }
}

