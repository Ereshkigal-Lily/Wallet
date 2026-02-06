package com.example.entity.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 币种转换请求
 */
@Data
public class ConvertCurrencyRequest {

    /**
     * 源币种符号
     */
    private String fromSymbol;

    /**
     * 目标币种符号
     */
    private String toSymbol;

    /**
     * 金额
     */
    private BigDecimal amount;
}

