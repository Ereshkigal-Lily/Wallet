package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.DepositRecord;
import com.example.mapper.DepositRecordMapper;
import com.example.service.DepositService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 充值服务实现类
 */
@Slf4j
@Service
public class DepositServiceImpl implements DepositService {
    
    @Autowired
    private DepositRecordMapper depositRecordMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveDepositRecord(DepositRecord depositRecord) {
        try {
            // 检查是否已存在
            DepositRecord existing = depositRecordMapper.selectByTxHash(depositRecord.getTxHash());
            
            if (existing != null) {
                log.debug("充值记录已存在: txHash={}", depositRecord.getTxHash());
                return true;
            }
            
            // 保存新记录
            depositRecord.setCreatedTime(new Date());
            depositRecord.setUpdatedTime(new Date());
            
            int rows = depositRecordMapper.insert(depositRecord);
            
            if (rows > 0) {
                log.info("保存充值记录成功: txHash={}, address={}, amount={}", 
                        depositRecord.getTxHash(), depositRecord.getAddress(), depositRecord.getAmount());
                
                // 发送通知（异步）
                notifyDeposit(depositRecord);
            }
            
            return rows > 0;
            
        } catch (Exception e) {
            log.error("保存充值记录失败: txHash={} - {}", 
                    depositRecord.getTxHash(), e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public List<DepositRecord> getDepositHistory(String address, String chainType) {
        try {
            return depositRecordMapper.selectByAddress(address, chainType);
        } catch (Exception e) {
            log.error("获取充值记录失败: address={}, chainType={} - {}", 
                    address, chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取充值记录失败");
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfirmations(String txHash, int confirmations, String status) {
        try {
            int rows = depositRecordMapper.updateConfirmations(txHash, confirmations, status);
            
            if (rows > 0) {
                log.debug("更新充值确认数: txHash={}, confirmations={}, status={}", 
                        txHash, confirmations, status);
            }
            
            return rows > 0;
            
        } catch (Exception e) {
            log.error("更新充值确认数失败: txHash={} - {}", txHash, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public List<DepositRecord> getPendingDeposits(String chainType) {
        try {
            return depositRecordMapper.selectPendingDeposits(chainType);
        } catch (Exception e) {
            log.error("获取待确认充值记录失败: chainType={} - {}", chainType, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "获取待确认充值记录失败");
        }
    }
    
    @Override
    public void notifyDeposit(DepositRecord depositRecord) {
        try {
            // TODO: 实现推送通知逻辑
            // 1. WebSocket 推送给在线用户
            // 2. 发送推送通知（Firebase/APNs）
            // 3. 发送邮件通知（可选）
            
            log.info("充值通知: address={}, amount={}, txHash={}", 
                    depositRecord.getAddress(), 
                    depositRecord.getAmount(), 
                    depositRecord.getTxHash());
            
            // 标记为已通知
            depositRecord.setIsNotified(1);
            depositRecordMapper.updateById(depositRecord);
            
        } catch (Exception e) {
            log.error("发送充值通知失败: txHash={} - {}", 
                    depositRecord.getTxHash(), e.getMessage(), e);
        }
    }
}

