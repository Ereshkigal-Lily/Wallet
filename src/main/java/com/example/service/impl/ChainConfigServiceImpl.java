package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.ChainConfig;
import com.example.mapper.ChainConfigMapper;
import com.example.service.ChainConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 区块链配置服务实现类
 */
@Slf4j
@Service
public class ChainConfigServiceImpl implements ChainConfigService {

    @Autowired
    private ChainConfigMapper chainConfigMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Redis缓存key前缀
    private static final String CACHE_KEY_PREFIX = "chain:config:";

    private static final String CACHE_KEY_ALL_ENABLED = "chain:config:all:enabled";

    // 缓存过期时间：1小时
    private static final long CACHE_EXPIRE_TIME = 1;

    @Override
    public List<ChainConfig> getEnabledChains() {
        // 先从缓存获取
        @SuppressWarnings("unchecked")
        List<ChainConfig> cached = (List<ChainConfig>) redisTemplate.opsForValue().get(CACHE_KEY_ALL_ENABLED);
        if (cached != null && !cached.isEmpty()) {
            log.debug("从缓存获取所有启用的链配置，数量: {}", cached.size());
            return cached;
        }

        // 从数据库查询
        List<ChainConfig> chains = chainConfigMapper.selectEnabledChains();

        // 缓存结果
        if (chains != null && !chains.isEmpty()) {
            redisTemplate.opsForValue().set(CACHE_KEY_ALL_ENABLED, chains, CACHE_EXPIRE_TIME, TimeUnit.HOURS);
            log.debug("缓存所有启用的链配置，数量: {}", chains.size());
        }

        return chains;
    }

    @Override
    public ChainConfig getByChainType(String chainType) {
        if (chainType == null || chainType.trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_TYPE_EMPTY);
        }

        // 先从缓存获取
        String cacheKey = CACHE_KEY_PREFIX + chainType;
        ChainConfig cached = (ChainConfig) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取链配置: {}", chainType);
            return cached;
        }

        // 从数据库查询
        ChainConfig chainConfig = chainConfigMapper.selectByChainType(chainType);
        if (chainConfig == null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_SUPPORTED);
        }

        // 缓存结果
        redisTemplate.opsForValue().set(cacheKey, chainConfig, CACHE_EXPIRE_TIME, TimeUnit.HOURS);
        log.debug("缓存链配置: {}", chainType);

        return chainConfig;
    }

    @Override
    public ChainConfig createChainConfig(ChainConfig chainConfig) {
        // 参数校验
        validateChainConfig(chainConfig);

        // 检查链类型是否已存在
        ChainConfig existing = chainConfigMapper.selectByChainType(chainConfig.getChainType());
        if (existing != null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_ALREADY_EXISTS);
        }

        // 设置创建时间
        chainConfig.setCreatedTime(new Date());
        chainConfig.setUpdatedTime(new Date());

        // 默认启用
        if (chainConfig.getIsEnabled() == null) {
            chainConfig.setIsEnabled(1);
        }

        // 插入数据库
        Integer result = chainConfigMapper.insert(chainConfig);
        if (result == null || result <= 0) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_CREATE_FAILED);
        }

        // 清除缓存
        clearCache(chainConfig.getChainType());

        log.info("创建链配置成功: {}", chainConfig.getChainType());
        return chainConfig;
    }

    @Override
    public ChainConfig updateChainConfig(Long id, ChainConfig chainConfig) {
        if (id == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR);
        }

        // 检查配置是否存在
        ChainConfig existing = chainConfigMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_FOUND);
        }

        // 参数校验
        validateChainConfig(chainConfig);

        // 如果修改了链类型，检查新类型是否已存在
        if (!existing.getChainType().equals(chainConfig.getChainType())) {
            ChainConfig duplicate = chainConfigMapper.selectByChainType(chainConfig.getChainType());
            if (duplicate != null && !duplicate.getId().equals(id)) {
                throw new BusinessException(ResponseCodeEnum.CHAIN_ALREADY_EXISTS);
            }
        }

        // 设置ID和更新时间
        chainConfig.setId(id);
        chainConfig.setUpdatedTime(new Date());

        // 更新数据库
        Integer result = chainConfigMapper.updateById(chainConfig);
        if (result == null || result <= 0) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_UPDATE_FAILED);
        }

        // 清除缓存（旧类型和新类型）
        clearCache(existing.getChainType());
        if (!existing.getChainType().equals(chainConfig.getChainType())) {
            clearCache(chainConfig.getChainType());
        }

        log.info("更新链配置成功: {} -> {}", existing.getChainType(), chainConfig.getChainType());
        return chainConfig;
    }

    @Override
    public void updateChainEnabled(Long id, Integer isEnabled) {
        if (id == null || isEnabled == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR);
        }

        // 检查配置是否存在
        ChainConfig existing = chainConfigMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_FOUND);
        }

        // 更新启用状态
        Integer result = chainConfigMapper.updateEnabled(id, isEnabled);
        if (result == null || result <= 0) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_UPDATE_FAILED);
        }

        // 清除缓存
        clearCache(existing.getChainType());

        log.info("更新链启用状态成功: {} -> {}", existing.getChainType(), isEnabled == 1 ? "启用" : "禁用");
    }

    @Override
    public void deleteChainConfig(Long id) {
        if (id == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR);
        }

        // 检查配置是否存在
        ChainConfig existing = chainConfigMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NOT_FOUND);
        }

        // 删除数据库记录
        Integer result = chainConfigMapper.deleteById(id);
        if (result == null || result <= 0) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_DELETE_FAILED);
        }

        // 清除缓存
        clearCache(existing.getChainType());

        log.info("删除链配置成功: {}", existing.getChainType());
    }

    @Override
    public boolean isChainSupported(String chainType) {
        if (chainType == null || chainType.trim().isEmpty()) {
            return false;
        }

        try {
            ChainConfig config = getByChainType(chainType);
            return config != null && config.getIsEnabled() == 1;
        } catch (BusinessException e) {
            return false;
        }
    }

    /**
     * 参数校验
     */
    private void validateChainConfig(ChainConfig chainConfig) {
        if (chainConfig.getChainType() == null || chainConfig.getChainType().trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_TYPE_EMPTY);
        }
        if (chainConfig.getChainName() == null || chainConfig.getChainName().trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NAME_EMPTY);
        }
        if (chainConfig.getRpcUrl() == null || chainConfig.getRpcUrl().trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_RPC_URL_EMPTY);
        }
        if (chainConfig.getNativeSymbol() == null || chainConfig.getNativeSymbol().trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CHAIN_NATIVE_SYMBOL_EMPTY);
        }
    }

    /**
     * 清除缓存
     */
    private void clearCache(String chainType) {
        // 清除单个链配置缓存
        redisTemplate.delete(CACHE_KEY_PREFIX + chainType);
        // 清除所有启用链配置缓存
        redisTemplate.delete(CACHE_KEY_ALL_ENABLED);
        log.debug("清除链配置缓存: {}", chainType);
    }
}

