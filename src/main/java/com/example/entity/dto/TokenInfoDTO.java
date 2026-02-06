package com.example.entity.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 代币信息 DTO
 * 用于返回给客户端的代币信息
 */
@Data
public class TokenInfoDTO {
    
    /**
     * 链类型
     */
    private String chainType;
    
    /**
     * 合约地址（原生币为null）
     */
    private String contractAddress;
    
    /**
     * 代币符号
     */
    private String symbol;
    
    /**
     * 代币名称
     */
    private String name;
    
    /**
     * 精度
     */
    private Integer decimals;
    
    /**
     * 图标URL
     */
    private String logoUrl;
    
    /**
     * 当前价格（美元）
     */
    private BigDecimal currentPriceUsd;
    
    /**
     * 当前价格（人民币）
     */
    private BigDecimal currentPriceCny;
    
    /**
     * 24小时涨跌幅（%）
     */
    private BigDecimal priceChange24h;
    
    /**
     * 市值
     */
    private BigDecimal marketCap;
    
    /**
     * 24小时交易量
     */
    private BigDecimal volume24h;
    
    /**
     * 是否热门
     */
    private Boolean isHot;
}

