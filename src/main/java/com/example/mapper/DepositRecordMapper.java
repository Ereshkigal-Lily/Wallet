package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.DepositRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 充值记录 Mapper
 */
@Mapper
public interface DepositRecordMapper extends BaseMapper<DepositRecord> {
    
    /**
     * 根据交易哈希查询
     */
    DepositRecord selectByTxHash(@Param("txHash") String txHash);
    
    /**
     * 根据地址查询充值记录
     */
    List<DepositRecord> selectByAddress(@Param("address") String address, 
                                        @Param("chainType") String chainType);
    
    /**
     * 查询待确认的充值记录
     */
    List<DepositRecord> selectPendingDeposits(@Param("chainType") String chainType);
    
    /**
     * 更新确认数
     */
    Integer updateConfirmations(@Param("txHash") String txHash, 
                               @Param("confirmations") Integer confirmations,
                               @Param("status") String status);
}

