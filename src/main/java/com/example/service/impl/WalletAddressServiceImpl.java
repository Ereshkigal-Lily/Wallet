package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.UserWalletAddress;
import com.example.mapper.UserWalletAddressMapper;
import com.example.service.AssetService;
import com.example.service.TokenViewMonitorService;
import com.example.service.WalletAddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 钱包地址管理服务实现类
 */
@Slf4j
@Service
public class WalletAddressServiceImpl implements WalletAddressService {
    
    @Autowired
    private UserWalletAddressMapper walletAddressMapper;
    
    @Autowired
    private AssetService assetService;
    
    @Autowired
    @Lazy
    private TokenViewMonitorService tokenViewMonitorService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addWatchAddress(String address, String chainType, String label, Long userId) {
        try {
            // 参数验证
            if (address == null || address.trim().isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "钱包地址不能为空");
            }
            
            if (chainType == null || chainType.trim().isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "链类型不能为空");
            }
            
            // 检查地址是否已存在
            UserWalletAddress existing = walletAddressMapper.selectByAddressAndChain(
                    address.trim().toLowerCase(), chainType);
            
            if (existing != null) {
                if (existing.getIsWatching() == 1) {
                    log.info("地址已在监听列表中: address={}, chainType={}", address, chainType);
                    return true;
                } else {
                    // 重新启用监听
                    existing.setIsWatching(1);
                    existing.setUpdatedTime(new Date());
                    int updated = walletAddressMapper.updateById(existing);
                    
                    // 同步到 Tokenview
                    if (updated > 0) {
                        syncToTokenview(chainType, address);
                    }
                    
                    return updated > 0;
                }
            }
            
            // 添加新地址
            UserWalletAddress walletAddress = new UserWalletAddress();
            walletAddress.setUserId(userId);
            walletAddress.setAddress(address.trim().toLowerCase());
            walletAddress.setChainType(chainType);
            walletAddress.setLabel(label);
            walletAddress.setIsWatching(1);
            walletAddress.setLastScanBlock(0L);
            walletAddress.setCreatedTime(new Date());
            walletAddress.setUpdatedTime(new Date());
            
            int rows = walletAddressMapper.insert(walletAddress);
            
            // 同步到 Tokenview
            if (rows > 0) {
                syncToTokenview(chainType, address);
            }
            
            log.info("添加监听地址成功: address={}, chainType={}", address, chainType);
            
            return rows > 0;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("添加监听地址失败: address={}, chainType={} - {}", 
                    address, chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "添加监听地址失败");
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeWatchAddress(String address, String chainType) {
        try {
            UserWalletAddress walletAddress = walletAddressMapper.selectByAddressAndChain(
                    address.toLowerCase(), chainType);
            
            if (walletAddress == null) {
                throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "监听地址不存在");
            }
            
            // 停止监听（逻辑删除）
            walletAddress.setIsWatching(0);
            walletAddress.setUpdatedTime(new Date());
            
            int rows = walletAddressMapper.updateById(walletAddress);
            
            // 从 Tokenview 移除监控
            if (rows > 0) {
                removeFromTokenview(chainType, address);
            }
            
            log.info("移除监听地址成功: address={}, chainType={}", address, chainType);
            
            return rows > 0;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("移除监听地址失败: address={}, chainType={} - {}", 
                    address, chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "移除监听地址失败");
        }
    }
    
    @Override
    public Map<String, Object> getAddressBalance(String address, String chainType) {
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 获取原生币余额
            result.put("nativeBalance", assetService.getNativeTokenBalance(chainType, address));
            
            // 可以扩展：获取该地址的所有代币余额
            // List<Map<String, Object>> tokenBalances = ...
            // result.put("tokenBalances", tokenBalances);
            
            result.put("address", address);
            result.put("chainType", chainType);
            
            return result;
            
        } catch (Exception e) {
            log.error("获取地址余额失败: address={}, chainType={} - {}", 
                    address, chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.ASSET_QUERY_FAILED, "获取地址余额失败");
        }
    }
    
    @Override
    public List<UserWalletAddress> getUserAddresses(Long userId) {
        try {
            // 注释：去中心化钱包模式下，userId 已不再使用
            // 如果 userId 为 null，返回所有监听地址（兼容旧代码）
            if (userId == null) {
                log.warn("getUserAddresses 方法传入 userId=null，返回所有监听地址（建议使用 getWatchingAddresses 方法）");
                return getWatchingAddresses(null);
            }
            
            List<UserWalletAddress> result = walletAddressMapper.selectByUserId(userId);
            log.info("获取用户地址列表: userId={}, count={}", userId, result.size());
            return result;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取用户地址列表失败: userId={} - {}", userId, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取用户地址列表失败");
        }
    }
    
    @Override
    public List<UserWalletAddress> getWatchingAddresses(String chainType) {
        try {
            List<UserWalletAddress> result = walletAddressMapper.selectWatchingAddresses(chainType);
            log.info("获取监听地址列表: chainType={}, count={}", chainType, result.size());
            return result;
        } catch (Exception e) {
            log.error("获取监听地址列表失败: chainType={} - {}", chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取监听地址列表失败");
        }
    }
    
    @Override
    public boolean isWatching(String address, String chainType) {
        try {
            UserWalletAddress walletAddress = walletAddressMapper.selectByAddressAndChain(
                    address.toLowerCase(), chainType);
            
            boolean result = walletAddress != null && walletAddress.getIsWatching() == 1;
            log.debug("检查地址监听状态: address={}, chainType={}, isWatching={}", 
                    address, chainType, result);
            return result;
            
        } catch (Exception e) {
            log.error("检查地址监听状态失败: address={}, chainType={} - {}", 
                    address, chainType, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 同步地址到 Tokenview 监控
     */
    private void syncToTokenview(String chainType, String address) {
        try {
            boolean added = tokenViewMonitorService.addMonitorAddress(chainType, address);
            if (added) {
                log.info("地址已同步到 Tokenview 监控: address={}, chainType={}", address, chainType);
            } else {
                log.warn("同步到 Tokenview 监控失败，但地址已保存: address={}, chainType={}", address, chainType);
            }
        } catch (Exception e) {
            log.error("同步到 Tokenview 监控异常: address={}, chainType={}, error={}", 
                    address, chainType, e.getMessage(), e);
            // 不抛出异常，因为地址已经保存成功
        }
    }
    
    /**
     * 从 Tokenview 移除监控
     */
    private void removeFromTokenview(String chainType, String address) {
        try {
            boolean removed = tokenViewMonitorService.removeMonitorAddress(chainType, address);
            if (removed) {
                log.info("地址已从 Tokenview 监控移除: address={}, chainType={}", address, chainType);
            } else {
                log.warn("从 Tokenview 监控移除失败，但地址状态已更新: address={}, chainType={}", address, chainType);
            }
        } catch (Exception e) {
            log.error("从 Tokenview 监控移除异常: address={}, chainType={}, error={}", 
                    address, chainType, e.getMessage(), e);
            // 不抛出异常，因为地址已经更新成功
        }
    }
}

