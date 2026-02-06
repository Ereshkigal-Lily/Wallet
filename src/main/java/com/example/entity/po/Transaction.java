package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 交易记录实体类
 * 对应数据库表：transaction
 */
@Data
@TableName("transaction")
public class Transaction {

    /**
     * 交易ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 钱包ID
     */
    private Long walletId;
    
    /**
     * 交易哈希
     */
    private String txHash;
    
    /**
     * 链类型
     */
    private String chainType;
    
    /**
     * 发送地址
     */
    private String fromAddress;
    
    /**
     * 接收地址
     */
    private String toAddress;
    
    /**
     * 金额
     */
    private String amount;
    
    /**
     * 代币符号
     */
    private String tokenSymbol;
    
    /**
     * Token合约地址
     */
    private String tokenContractAddress;
    
    /**
     * Gas价格
     */
    private String gasPrice;
    
    /**
     * Gas限制
     */
    private String gasLimit;
    
    /**
     * 实际使用的Gas
     */
    private String gasUsed;
    
    /**
     * 手续费
     */
    private String fee;
    
    /**
     * Nonce值
     */
    private Long nonce;
    
    /**
     * 状态：PENDING, SUCCESS, FAILED
     */
    private String status;
    
    /**
     * 区块号
     */
    private Long blockNumber;
    
    /**
     * 区块时间
     */
    private Date blockTimestamp;
    
    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 更新时间
     */
    private Date updatedTime;
}