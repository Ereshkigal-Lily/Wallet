package com.example.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Token Create（代币上链）通知
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TokenCreateNotification extends TokenViewTransactionNotification {
    
    /**
     * 创建者地址
     */
    @JsonProperty("creator")
    private String creator;
    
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
}

