package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.Wallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 钱包地址配置 Mapper（去中心化模式）
 */
@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {
    /**
     * 根据地址和链类型查询配置
     */
    Wallet selectByAddressAndChainType(@Param("address") String address, 
                                       @Param("chainType") String chainType);
}
