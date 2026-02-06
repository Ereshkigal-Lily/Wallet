package com.example.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Tokenview Webhook 通知实体
 * 当被监控地址的余额发生变化时，Tokenview 会推送此消息
 */
@Data
public class TokenViewWebhookNotification {
    
    /**
     * 被监控地址hash
     */
    @JsonProperty("address")
    private String address;
    
    /**
     * 交易hash
     */
    @JsonProperty("txid")
    private String txid;
    
    /**
     * 交易发生时间（UTC时间戳）
     */
    @JsonProperty("time")
    private Long time;
    
    /**
     * 通知第一次发出时此交易的确认数
     */
    @JsonProperty("confirmations")
    private Integer confirmations;
    
    /**
     * 余额变化数量（正数表示收款，负数表示转出）
     */
    @JsonProperty("value")
    private String value;
    
    /**
     * 交易发生在哪条链上（ETH, BTC, TRX等）
     */
    @JsonProperty("coin")
    private String coin;
    
    /**
     * 交易被打包的区块高度
     */
    @JsonProperty("height")
    private Long height;
    
    /**
     * Token地址（如果是token余额发生变化，这个字段就不是null）
     */
    @JsonProperty("tokenAddress")
    private String tokenAddress;
    
    /**
     * Token的符号单位（如 USDT）
     */
    @JsonProperty("tokenSymbol")
    private String tokenSymbol;
    
    /**
     * Token的数量变化
     */
    @JsonProperty("tokenValue")
    private String tokenValue;
    
    /**
     * 判断是否为 Token 交易
     */
    public boolean isTokenTransaction() {
        return tokenAddress != null && !tokenAddress.isEmpty();
    }
    
    /**
     * 判断是否为收款（正值）
     */
    public boolean isIncoming() {
        try {
            if (isTokenTransaction() && tokenValue != null) {
                return new BigDecimal(tokenValue).compareTo(BigDecimal.ZERO) > 0;
            } else if (value != null) {
                return new BigDecimal(value).compareTo(BigDecimal.ZERO) > 0;
            }
        } catch (Exception e) {
            // 解析失败，默认返回 false
        }
        return false;
    }
    
    /**
     * 判断是否为转出（负值）
     */
    public boolean isOutgoing() {
        try {
            if (isTokenTransaction() && tokenValue != null) {
                return new BigDecimal(tokenValue).compareTo(BigDecimal.ZERO) < 0;
            } else if (value != null) {
                return new BigDecimal(value).compareTo(BigDecimal.ZERO) < 0;
            }
        } catch (Exception e) {
            // 解析失败，默认返回 false
        }
        return false;
    }
    
    /**
     * 获取余额变化的绝对值
     */
    public BigDecimal getAbsoluteValue() {
        try {
            String val = isTokenTransaction() ? tokenValue : value;
            if (val != null) {
                return new BigDecimal(val).abs();
            }
        } catch (Exception e) {
            // 解析失败
        }
        return BigDecimal.ZERO;
    }
}

