package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户监听地址实体类
 * 用于去中心化钱包模式，监听用户地址的链上活动
 */
@Data
@TableName("user_wallet_address")
public class UserWalletAddress {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID（可选，去中心化钱包可能没有用户体系）
     */
    private Long userId;
    
    /**
     * 钱包地址
     */
    private String address;
    
    /**
     * 链类型
     */
    private String chainType;
    
    /**
     * 地址标签
     */
    private String label;
    
    /**
     * 是否监听：0-否，1-是
     */
    private Integer isWatching;
    
    /**
     * 最后扫描的区块号
     */
    private Long lastScanBlock;
    
    private Date createdTime;
    
    private Date updatedTime;
}

