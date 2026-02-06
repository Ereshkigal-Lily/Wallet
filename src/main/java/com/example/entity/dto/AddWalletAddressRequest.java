package com.example.entity.dto;

import lombok.Data;

/**
 * 添加监听地址请求
 */
@Data
public class AddWalletAddressRequest {
    
    /**
     * 钱包地址
     */
    private String address;
    
    /**
     * 链类型
     */
    private String chainType;
    
    /**
     * 地址标签（可选）
     */
    private String label;
}

