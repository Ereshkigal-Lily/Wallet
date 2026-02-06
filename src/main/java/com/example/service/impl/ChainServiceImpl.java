package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.ChainConfig;
import com.example.service.ChainConfigService;
import com.example.service.ChainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 区块链服务实现类
 * 重构为从数据库读取配置，替代硬编码方式
 */
@Slf4j
@Service
public class ChainServiceImpl implements ChainService {

    @Autowired
    private ChainConfigService chainConfigService;

    /**
     * 获取 Web3j 实例
     * 从数据库读取 RPC 配置
     */
    @Override
    public Web3j getWeb3j(String chainType) {
        ChainConfig chainConfig = chainConfigService.getByChainType(chainType);

        if (chainConfig == null || chainConfig.getIsEnabled() != 1) {
            log.error("链未启用或不存在: {}", chainType);
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_SUPPORTED);
        }

        String rpcUrl = chainConfig.getRpcUrl();
        if (rpcUrl == null || rpcUrl.trim().isEmpty()) {
            log.error("链RPC地址为空: {}", chainType);
            throw new BusinessException(ResponseCodeEnum.CHAIN_RPC_URL_EMPTY);
        }

        log.debug("创建Web3j实例，链: {}, RPC: {}", chainType, rpcUrl);
        return Web3j.build(new HttpService(rpcUrl));
    }

    /**
     * 获取链信息
     * 从数据库读取配置并转换为 Map 格式
     */
    @Override
    public Map<String, Object> getChainInfo(String chainType) {
        // 从数据库获取链配置
        ChainConfig chainConfig = chainConfigService.getByChainType(chainType);

        if (chainConfig == null) {
            log.error("链配置不存在: {}", chainType);
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_FOUND);
        }

        // 转换为 Map 格式（兼容旧接口）
        Map<String, Object> chainInfo = new HashMap<>();
        chainInfo.put("id", chainConfig.getId());
        chainInfo.put("chainType", chainConfig.getChainType());
        chainInfo.put("chainName", chainConfig.getChainName());
        chainInfo.put("chainId", chainConfig.getChainId());
        chainInfo.put("rpcUrl", chainConfig.getRpcUrl());
        chainInfo.put("explorerUrl", chainConfig.getExplorerUrl());
        chainInfo.put("nativeSymbol", chainConfig.getNativeSymbol());
        chainInfo.put("decimals", chainConfig.getDecimals());
        chainInfo.put("isEnabled", chainConfig.getIsEnabled());

        return chainInfo;
    }

    /**
     * 获取所有支持的链
     * 从数据库读取所有启用的链配置
     */
    @Override
    public List<Map<String, Object>> getSupportedChains() {
        // 从数据库获取所有启用的链
        List<ChainConfig> chainConfigs = chainConfigService.getEnabledChains();

        // 转换为 Map 列表（兼容旧接口）
        List<Map<String, Object>> chains = new ArrayList<>();
        for (ChainConfig config : chainConfigs) {
            Map<String, Object> chainInfo = new HashMap<>();
            chainInfo.put("id", config.getId());
            chainInfo.put("chainType", config.getChainType());
            chainInfo.put("chainName", config.getChainName());
            chainInfo.put("chainId", config.getChainId());
            chainInfo.put("rpcUrl", config.getRpcUrl());
            chainInfo.put("explorerUrl", config.getExplorerUrl());
            chainInfo.put("nativeSymbol", config.getNativeSymbol());
            chainInfo.put("decimals", config.getDecimals());
            chainInfo.put("sortOrder", config.getSortOrder());
            chains.add(chainInfo);
        }

        log.debug("获取支持的链列表，数量: {}", chains.size());
        return chains;
    }

    /**
     * 检查链是否支持
     * 从数据库检查链是否已配置且启用
     */
    @Override
    public boolean isChainSupported(String chainType) {
        return chainConfigService.isChainSupported(chainType);
    }
}