package com.example.service;

/**
 * 区块扫描服务接口
 * 用于监听链上交易，检测充值等事件
 */
public interface BlockScannerService {
    
    /**
     * 扫描指定链的新区块
     * @param chainType 链类型
     */
    void scanNewBlocks(String chainType);
    
    /**
     * 更新待确认交易的确认数
     * @param chainType 链类型
     */
    void updatePendingDeposits(String chainType);
    
    /**
     * 获取最后扫描的区块号
     * @param chainType 链类型
     * @return 区块号
     */
    Long getLastScannedBlock(String chainType);
    
    /**
     * 更新最后扫描的区块号
     * @param chainType 链类型
     * @param blockNumber 区块号
     */
    void updateLastScannedBlock(String chainType, Long blockNumber);
}

