package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 代币元数据实体类
 * 用于缓存热门代币的信息和价格数据
 */
@Data
@TableName("token_metadata")
public class TokenMetadata {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 链类型：ETH, BSC, Polygon等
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
     * CoinGecko ID
     */
    private String coingeckoId;
    
    /**
     * 当前价格（美元）
     */
    private BigDecimal currentPriceUsd;
    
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
     * 是否热门：0-否，1-是
     */
    private Integer isHot;
    
    /**
     * 显示顺序
     */
    private Integer displayOrder;
    
    /**
     * 价格更新时间
     */
    private Date priceUpdatedTime;
    
    private Date createdTime;
    
    private Date updatedTime;
}

