package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.UserWalletAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户钱包地址 Mapper
 */
@Mapper
public interface UserWalletAddressMapper extends BaseMapper<UserWalletAddress> {
    
    /**
     * 根据地址和链类型查询
     */
    UserWalletAddress selectByAddressAndChain(@Param("address") String address, 
                                               @Param("chainType") String chainType);
    
    /**
     * 查询所有正在监听的地址
     */
    List<UserWalletAddress> selectWatchingAddresses(@Param("chainType") String chainType);
    
    /**
     * 根据用户ID查询地址列表
     */
    List<UserWalletAddress> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 更新最后扫描区块
     */
    Integer updateLastScanBlock(@Param("address") String address,
                                @Param("chainType") String chainType,
                                @Param("lastScanBlock") Long lastScanBlock);
}

