package com.example.service;

import com.example.entity.po.DepositRecord;

import java.util.List;

/**
 * 充值服务接口
 */
public interface DepositService {
    
    /**
     * 保存充值记录
     * @param depositRecord 充值记录
     * @return 是否成功
     */
    boolean saveDepositRecord(DepositRecord depositRecord);
    
    /**
     * 获取地址的充值记录
     * @param address 钱包地址
     * @param chainType 链类型
     * @return 充值记录列表
     */
    List<DepositRecord> getDepositHistory(String address, String chainType);
    
    /**
     * 更新充值记录的确认数
     * @param txHash 交易哈希
     * @param confirmations 确认数
     * @param status 状态
     * @return 是否成功
     */
    boolean updateConfirmations(String txHash, int confirmations, String status);
    
    /**
     * 获取待确认的充值记录
     * @param chainType 链类型
     * @return 待确认的充值记录列表
     */
    List<DepositRecord> getPendingDeposits(String chainType);
    
    /**
     * 处理充值通知
     * @param depositRecord 充值记录
     */
    void notifyDeposit(DepositRecord depositRecord);
}

