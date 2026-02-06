package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.TokenMetadata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 代币元数据 Mapper
 */
@Mapper
public interface TokenMetadataMapper extends BaseMapper<TokenMetadata> {
    
    /**
     * 查询热门代币
     */
    List<TokenMetadata> selectHotTokens(@Param("chainType") String chainType);
    
    /**
     * 根据链类型和合约地址查询
     */
    TokenMetadata selectByChainAndContract(@Param("chainType") String chainType, 
                                           @Param("contractAddress") String contractAddress);
    
    /**
     * 根据 CoinGecko ID 查询
     */
    TokenMetadata selectByCoingeckoId(@Param("coingeckoId") String coingeckoId);
    
    /**
     * 搜索代币
     */
    List<TokenMetadata> searchTokens(@Param("keyword") String keyword);
    
    /**
     * 批量更新价格信息
     */
    Integer batchUpdatePrice(List<TokenMetadata> tokens);
}

