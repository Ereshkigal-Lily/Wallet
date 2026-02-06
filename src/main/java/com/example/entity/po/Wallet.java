package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 钱包地址配置实体类（去中心化模式）
 * 对应数据库表：wallet_address_config
 * 注意：钱包私钥和助记词由客户端管理，后端仅存储地址配置
 */
@Data
@TableName("wallet_address_config")
public class Wallet {

    /**
     * 配置ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 钱包地址（唯一标识）
     */
    private String address;
    
    /**
     * 链类型：ETH, BSC, Polygon等
     */
    private String chainType;
    
    /**
     * 地址标签/名称
     */
    private String label;
    
    /**
     * 是否监听: 1-是，0-否
     */
    private Integer isWatching;
    
    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 更新时间
     */
    private Date updatedTime;
}