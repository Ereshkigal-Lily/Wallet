package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 区块链配置实体类
 * 对应数据库表：chain_config
 */
@Data
@TableName("chain_config")
public class ChainConfig {
    
    /**
     * 配置ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 链类型（唯一标识）：ETH, BSC, Polygon 等
     */
    private String chainType;
    
    /**
     * 链名称：Ethereum, BNB Smart Chain 等
     */
    private String chainName;
    
    /**
     * 链ID（EVM链特有）：1(Ethereum), 56(BSC), 137(Polygon)
     */
    private Long chainId;
    
    /**
     * RPC 节点地址
     */
    private String rpcUrl;
    
    /**
     * 区块链浏览器地址
     */
    private String explorerUrl;
    
    /**
     * 原生币符号：ETH, BNB, MATIC 等
     */
    private String nativeSymbol;
    
    /**
     * 原生币精度（默认18）
     */
    private Integer decimals;
    
    /**
     * 是否启用：1-启用，0-禁用
     */
    private Integer isEnabled;
    
    /**
     * 排序顺序
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 更新时间
     */
    private Date updatedTime;
}

