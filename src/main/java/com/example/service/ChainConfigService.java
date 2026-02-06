package com.example.service;

import com.example.entity.po.ChainConfig;

import java.util.List;

/**
 * 区块链配置服务接口
 */
public interface ChainConfigService {
    
    /**
     * 获取所有启用的链配置
     * @return 链配置列表
     */
    List<ChainConfig> getEnabledChains();
    
    /**
     * 根据链类型获取配置
     * @param chainType 链类型
     * @return 链配置
     */
    ChainConfig getByChainType(String chainType);
    
    /**
     * 创建链配置
     * @param chainConfig 链配置
     * @return 创建的链配置
     */
    ChainConfig createChainConfig(ChainConfig chainConfig);
    
    /**
     * 更新链配置
     * @param id 配置ID
     * @param chainConfig 链配置
     * @return 更新的链配置
     */
    ChainConfig updateChainConfig(Long id, ChainConfig chainConfig);
    
    /**
     * 启用/禁用链
     * @param id 配置ID
     * @param isEnabled 是否启用
     */
    void updateChainEnabled(Long id, Integer isEnabled);
    
    /**
     * 删除链配置
     * @param id 配置ID
     */
    void deleteChainConfig(Long id);
    
    /**
     * 检查链是否支持
     * @param chainType 链类型
     * @return 是否支持
     */
    boolean isChainSupported(String chainType);
}

