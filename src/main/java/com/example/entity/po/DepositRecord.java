package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 充值记录实体类
 * 记录用户地址的充值交易
 */
@Data
@TableName("deposit_record")
public class DepositRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 充值地址
     */
    private String address;
    
    /**
     * 链类型
     */
    private String chainType;
    
    /**
     * 交易哈希
     */
    private String txHash;
    
    /**
     * 发送地址
     */
    private String fromAddress;
    
    /**
     * 金额（原始值）
     */
    private String amount;
    
    /**
     * Token合约地址（原生币为null）
     */
    private String tokenContractAddress;
    
    /**
     * 代币符号
     */
    private String tokenSymbol;
    
    /**
     * 区块号
     */
    private Long blockNumber;
    
    /**
     * 区块时间
     */
    private Date blockTimestamp;
    
    /**
     * 确认数
     */
    private Integer confirmations;
    
    /**
     * 状态：PENDING, CONFIRMED
     */
    private String status;
    
    /**
     * 是否已通知：0-否，1-是
     */
    private Integer isNotified;
    
    private Date createdTime;
    
    private Date updatedTime;
}

