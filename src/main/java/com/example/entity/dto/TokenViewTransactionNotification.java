package com.example.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Tokenview 交易监控通知基类
 * 所有交易监控消息的共同字段
 */
@Data
public class TokenViewTransactionNotification {
    
    /**
     * 链类型（ETH, BTC, TRX等）
     */
    @JsonProperty("coin")
    private String coin;
    
    /**
     * 确认数
     */
    @JsonProperty("confirmations")
    private Integer confirmations;
    
    /**
     * 交易发生的块高
     */
    @JsonProperty("height")
    private Long height;
    
    /**
     * 交易发生在哪条链上
     */
    @JsonProperty("network")
    private String network;
    
    /**
     * 交易发生时间（UTC时间戳）
     */
    @JsonProperty("time")
    private Long time;
    
    /**
     * 消息类型
     * - tokencreate: 代币上链
     * - tokentransfervolume: 代币交易大额异动
     * - event: Web3 Event
     */
    @JsonProperty("txChangeType")
    private String txChangeType;
    
    /**
     * 交易hash
     */
    @JsonProperty("txid")
    private String txid;
    
    /**
     * 判断是否为代币上链消息
     */
    public boolean isTokenCreate() {
        return "tokencreate".equals(txChangeType);
    }
    
    /**
     * 判断是否为代币交易大额异动消息
     */
    public boolean isTokenTransferVolume() {
        return "tokentransfervolume".equals(txChangeType);
    }
    
    /**
     * 判断是否为 Web3 Event 消息
     */
    public boolean isWeb3Event() {
        return "event".equals(txChangeType);
    }
}

