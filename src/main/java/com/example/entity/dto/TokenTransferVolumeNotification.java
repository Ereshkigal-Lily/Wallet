package com.example.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Token Transfer Volume（代币交易大额异动）通知
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TokenTransferVolumeNotification extends TokenViewTransactionNotification {
    
    /**
     * 转出地址
     */
    @JsonProperty("fromAddr")
    private String fromAddr;
    
    /**
     * 接收地址
     */
    @JsonProperty("toAddr")
    private String toAddr;
    
    /**
     * Token 地址
     */
    @JsonProperty("tokenAddress")
    private String tokenAddress;
    
    /**
     * Token 类型（如 RC20）
     */
    @JsonProperty("tokenCategory")
    private String tokenCategory;
    
    /**
     * Token 精度
     */
    @JsonProperty("tokenDecimal")
    private String tokenDecimal;
    
    /**
     * Token 名称
     */
    @JsonProperty("tokenName")
    private String tokenName;
    
    /**
     * Token 简称
     */
    @JsonProperty("tokenSymbol")
    private String tokenSymbol;
    
    /**
     * 总发行量
     */
    @JsonProperty("totalSupply")
    private String totalSupply;
    
    /**
     * 转账金额（原始值，需要根据精度转换）
     */
    @JsonProperty("value")
    private String value;
    
    /**
     * 获取转账金额（转换为可读格式）
     */
    public BigDecimal getTransferAmount() {
        try {
            if (value == null || value.isEmpty()) {
                return BigDecimal.ZERO;
            }
            
            BigInteger rawValue = new BigInteger(value);
            int decimals = Integer.parseInt(tokenDecimal != null ? tokenDecimal : "18");
            
            return new BigDecimal(rawValue)
                    .divide(BigDecimal.TEN.pow(decimals), decimals, java.math.RoundingMode.HALF_UP);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}

