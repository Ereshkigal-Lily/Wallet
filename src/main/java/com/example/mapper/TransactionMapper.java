package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.Transaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
    /**
     * 根据钱包ID查询交易列表
     */
    List<Transaction> selectByWalletId(Long walletId);

    /**
     * 根据交易哈希查询
     */
    Transaction selectByTxHash(String txHash);

    /**
     * 根据用户ID查询交易列表
     */
    List<Transaction> selectByUserId(Long userId);

    /**
     * 动态插入交易记录
     */
    Integer insertTransaction(Transaction transaction);

    /**
     * 更新交易状态
     */
    Integer updateTransactionStatus(
            @Param("txHash") String txHash,
            @Param("status") String status,
            @Param("gasUsed") String gasUsed,
            @Param("fee") String fee,
            @Param("blockNumber") Long blockNumber,
            @Param("blockTimestamp") java.util.Date blockTimestamp,
            @Param("updatedTime") java.util.Date updatedTime
    );
}