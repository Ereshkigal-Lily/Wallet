package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.Wallet;
import com.example.mapper.WalletMapper;
import com.example.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 钱包服务实现类（去中心化模式）
 * 仅提供地址配置管理，不涉及私钥
 */
@Slf4j
@Service
public class WalletServiceImpl implements WalletService {

    @Autowired
    private WalletMapper walletMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Wallet addWalletConfig(String address, String chainType, String label) {
        log.info("添加钱包地址配置: address={}, chainType={}, label={}", address, chainType, label);
        
        // 检查是否已存在
        Wallet existing = walletMapper.selectByAddressAndChainType(address, chainType);
        if (existing != null) {
            log.warn("地址配置已存在: address={}, chainType={}", address, chainType);
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "该地址配置已存在");
        }
        
        // 创建新配置
        Wallet wallet = new Wallet();
        wallet.setAddress(address.toLowerCase());  // 统一转为小写
        wallet.setChainType(chainType);
        wallet.setLabel(label != null ? label : "My Wallet");
        wallet.setIsWatching(1);  // 默认开启监听
        wallet.setCreatedTime(new Date());
        wallet.setUpdatedTime(new Date());
        
        walletMapper.insert(wallet);
        
        log.info("地址配置添加成功: id={}, address={}", wallet.getId(), wallet.getAddress());
        
        return wallet;
    }

    @Override
    public Wallet getWalletByAddress(String address, String chainType) {
        log.info("查询地址配置: address={}, chainType={}", address, chainType);
        return walletMapper.selectByAddressAndChainType(address.toLowerCase(), chainType);
    }

    @Override
    public Wallet getWalletById(Long id) {
        log.info("查询地址配置: id={}", id);
        Wallet wallet = walletMapper.selectById(id);
        if (wallet == null) {
            log.warn("地址配置不存在: id={}", id);
            throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
        }
        return wallet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Wallet updateLabel(String address, String chainType, String newLabel) {
        log.info("更新地址标签: address={}, chainType={}, newLabel={}", address, chainType, newLabel);
        
        Wallet wallet = walletMapper.selectByAddressAndChainType(address.toLowerCase(), chainType);
        if (wallet == null) {
            log.warn("地址配置不存在: address={}, chainType={}", address, chainType);
            throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
        }
        
        wallet.setLabel(newLabel);
        wallet.setUpdatedTime(new Date());
        walletMapper.updateById(wallet);
        
        log.info("地址标签更新成功: id={}, newLabel={}", wallet.getId(), newLabel);
        return wallet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWatchingStatus(String address, String chainType, Integer isWatching) {
        log.info("更新监听状态: address={}, chainType={}, isWatching={}", address, chainType, isWatching);
        
        Wallet wallet = walletMapper.selectByAddressAndChainType(address.toLowerCase(), chainType);
        if (wallet == null) {
            log.warn("地址配置不存在: address={}, chainType={}", address, chainType);
            throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
        }
        
        wallet.setIsWatching(isWatching);
        wallet.setUpdatedTime(new Date());
        int updated = walletMapper.updateById(wallet);
        
        log.info("监听状态更新成功: id={}, isWatching={}", wallet.getId(), isWatching);
        return updated > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteWalletConfig(String address, String chainType) {
        log.info("删除地址配置: address={}, chainType={}", address, chainType);
        
        Wallet wallet = walletMapper.selectByAddressAndChainType(address.toLowerCase(), chainType);
        if (wallet == null) {
            log.warn("地址配置不存在: address={}, chainType={}", address, chainType);
            return false;
        }
        
        int deleted = walletMapper.deleteById(wallet.getId());
        
        log.info("地址配置删除成功: id={}", wallet.getId());
        
        return deleted > 0;
    }
}
