package com.example.service;

import com.example.entity.po.Wallet;

/**
 * 钱包服务接口（去中心化模式）
 * 注意：去中心化模式下，后端仅存储地址配置，不涉及私钥
 */
public interface WalletService {
    /**
     * 添加钱包地址配置
     */
    Wallet addWalletConfig(String address, String chainType, String label);

    /**
     * 根据地址和链类型查询配置
     */
    Wallet getWalletByAddress(String address, String chainType);

    /**
     * 根据ID查询配置
     */
    Wallet getWalletById(Long id);

    /**
     * 更新地址标签
     */
    Wallet updateLabel(String address, String chainType, String newLabel);

    /**
     * 设置是否监听
     */
    boolean updateWatchingStatus(String address, String chainType, Integer isWatching);

    /**
     * 删除地址配置
     */
    boolean deleteWalletConfig(String address, String chainType);
}
