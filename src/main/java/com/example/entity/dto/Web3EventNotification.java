package com.example.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Web3 Event 通知
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Web3EventNotification extends TokenViewTransactionNotification {
    
    /**
     * 监控的地址
     */
    @JsonProperty("address")
    private String address;
    
    /**
     * Event 数据（JSON 字符串）
     */
    @JsonProperty("event")
    private String event;
    
    /**
     * 监控的 topic
     */
    @JsonProperty("topic")
    private String topic;
}

