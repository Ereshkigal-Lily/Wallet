package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.WalletToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 钱包Token Mapper
 * SQL实现在 WalletTokenMapper.xml 中
 */
@Mapper
public interface WalletTokenMapper extends BaseMapper<WalletToken> {

    /**
     * 根据钱包ID查询可见的Token列表
     * @param walletId 钱包ID
     * @return Token列表
     */
    List<WalletToken> selectVisibleByWalletId(@Param("walletId") Long walletId);

    /**
     * 根据钱包ID和链类型查询Token列表
     * @param walletId 钱包ID
     * @param chainType 链类型
     * @return Token列表
     */
    List<WalletToken> selectByWalletIdAndChainType(@Param("walletId") Long walletId, @Param("chainType") String chainType);

    /**
     * 检查Token是否已存在
     * @param walletId 钱包ID
     * @param chainType 链类型
     * @param tokenContractAddress Token合约地址
     * @return Token对象，不存在返回null
     */
    WalletToken selectByWalletAndContract(@Param("walletId") Long walletId, 
                                           @Param("chainType") String chainType, 
                                           @Param("tokenContractAddress") String tokenContractAddress);

    /**
     * 动态插入Token
     * @param token Token对象
     * @return 影响的行数
     */
    Integer insertToken(WalletToken token);

    /**
     * 更新Token可见性
     * @param tokenId Token ID
     * @param walletId 钱包ID
     * @param isVisible 是否可见
     * @param updatedTime 更新时间
     * @return 影响的行数
     */
    Integer updateVisibility(@Param("tokenId") Long tokenId,
                            @Param("walletId") Long walletId,
                            @Param("isVisible") Integer isVisible,
                            @Param("updatedTime") java.util.Date updatedTime);
}

