package com.example.service;

import com.example.entity.po.UserWalletAddress;

import java.util.List;
import java.util.Map;

/**
 * 钱包地址管理服务接口
 */
public interface WalletAddressService {
    
    /**
     * 添加监听地址
     * @param address 钱包地址
     * @param chainType 链类型
     * @param label 地址标签（可选）
     * @param userId 用户ID（可选）
     * @return 是否成功
     */
    boolean addWatchAddress(String address, String chainType, String label, Long userId);
    
    /**
     * 移除监听地址
     * @param address 钱包地址
     * @param chainType 链类型
     * @return 是否成功
     */
    boolean removeWatchAddress(String address, String chainType);
    
    /**
     * 获取地址余额
     * @param address 钱包地址
     * @param chainType 链类型
     * @return 余额信息
     */
    Map<String, Object> getAddressBalance(String address, String chainType);
    
    /**
     * 获取用户的监听地址列表
     * @param userId 用户ID（可选，为null时返回所有地址）
     * @return 地址列表
     * @deprecated 去中心化钱包模式下已不再使用 userId，建议使用 {@link #getWatchingAddresses(String)} 方法
     */
    @Deprecated
    List<UserWalletAddress> getUserAddresses(Long userId);
    
    /**
     * 获取所有正在监听的地址
     * @param chainType 链类型（可选）
     * @return 地址列表
     */
    List<UserWalletAddress> getWatchingAddresses(String chainType);
    
    /**
     * 检查地址是否正在被监听
     * @param address 钱包地址
     * @param chainType 链类型
     * @return 是否正在监听
     */
    boolean isWatching(String address, String chainType);
}

