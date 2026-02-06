package com.example.config;

import com.example.entity.po.UserWalletAddress;
import com.example.service.TokenViewMonitorService;
import com.example.service.WalletAddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tokenview 监控初始化器
 * 在应用启动时，将数据库中的监听地址同步到 Tokenview
 */
@Slf4j
@Component
public class TokenviewMonitorInitializer implements CommandLineRunner {
    
    @Autowired
    private WalletAddressService walletAddressService;
    
    @Autowired
    @Lazy
    private TokenViewMonitorService tokenViewMonitorService;
    
    @Override
    public void run(String... args) {
        log.info("========== 开始同步监听地址到 Tokenview（使用模拟数据模式）==========");
        
        try {
            // 获取所有正在监听的地址（使用模拟数据，不调用数据库）
            List<UserWalletAddress> watchingAddresses = walletAddressService.getWatchingAddresses(null);
            
            if (watchingAddresses == null || watchingAddresses.isEmpty()) {
                log.info("没有需要同步的监听地址");
                return;
            }
            
            log.info("发现 {} 个监听地址需要同步", watchingAddresses.size());
            
            int successCount = 0;
            int failCount = 0;
            int skipCount = 0;
            
            for (UserWalletAddress address : watchingAddresses) {
                try {
                    // 检查是否支持该链类型
                    List<String> supportedChains = tokenViewMonitorService.getSupportedChains();
                    if (!supportedChains.contains(address.getChainType())) {
                        log.debug("跳过不支持的链类型: address={}, chainType={}", 
                                address.getAddress(), address.getChainType());
                        skipCount++;
                        continue;
                    }
                    
                    // 添加到 Tokenview 监控
                    boolean added = tokenViewMonitorService.addMonitorAddress(
                            address.getChainType(), 
                            address.getAddress()
                    );
                    
                    if (added) {
                        log.debug("同步成功: address={}, chainType={}", 
                                address.getAddress(), address.getChainType());
                        successCount++;
                    } else {
                        log.warn("同步失败: address={}, chainType={}", 
                                address.getAddress(), address.getChainType());
                        failCount++;
                    }
                    
                    // 避免 API 限流，每次请求间隔 100ms
                    Thread.sleep(100);
                    
                } catch (Exception e) {
                    log.error("同步地址异常: address={}, chainType={}, error={}", 
                            address.getAddress(), address.getChainType(), e.getMessage());
                    failCount++;
                }
            }
            
            log.info("========== 地址同步完成 ==========");
            log.info("总数: {}, 成功: {}, 失败: {}, 跳过: {}", 
                    watchingAddresses.size(), successCount, failCount, skipCount);
            
        } catch (Exception e) {
            log.error("同步监听地址失败: {}", e.getMessage(), e);
        }
    }
}

