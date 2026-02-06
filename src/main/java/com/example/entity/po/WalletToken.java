package com.example.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 钱包Token实体类
 * 用于存储用户添加的ERC20等代币
 */
@Data
@TableName("wallet_token")
public class WalletToken {

    /**
     * Token ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 钱包ID
     */
    private Long walletId;

    /**
     * 链类型（ETH, BSC, Polygon等）
     */
    private String chainType;

    /**
     * Token合约地址
     */
    private String tokenContractAddress;

    /**
     * Token符号（USDT, USDC等）
     */
    private String tokenSymbol;

    /**
     * Token名称
     */
    private String tokenName;

    /**
     * Token精度（小数位数）
     */
    private Integer decimals;

    /**
     * Token图标URL
     */
    private String logoUrl;

    /**
     * 是否可见：1-显示，0-隐藏
     */
    private Integer isVisible;

    /**
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 添加时间
     */
    private Date createdTime;

    /**
     * 更新时间
     */
    private Date updatedTime;
}

