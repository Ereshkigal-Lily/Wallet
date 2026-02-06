package com.example.service;

import com.example.entity.dto.TokenInfoDTO;
import com.example.entity.po.TokenMetadata;

import java.util.List;
import java.util.Map;

/**
 * 代币行情服务接口
 */
public interface TokenMarketService {
    
    /**
     * 获取热门代币列表
     * @param chainType 链类型（可选）
     * @return 热门代币列表
     */
    List<TokenInfoDTO> getHotTokens(String chainType);
    
    /**
     * 搜索代币
     * @param keyword 关键词
     * @return 代币列表
     */
    List<TokenInfoDTO> searchTokens(String keyword);
    
    /**
     * 获取代币价格
     * @param chainType 链类型
     * @param contractAddress 合约地址（原生币传null）
     * @return 价格信息
     */
    Map<String, Object> getTokenPrice(String chainType, String contractAddress);
    
    /**
     * 获取代币详细信息
     * @param chainType 链类型
     * @param contractAddress 合约地址（原生币传null）
     * @return 代币信息
     */
    TokenInfoDTO getTokenInfo(String chainType, String contractAddress);
    
    /**
     * 从 CoinGecko 同步热门代币价格
     */
    void syncHotTokenPrices();
    
    /**
     * 添加或更新代币元数据
     * @param tokenMetadata 代币元数据
     * @return 是否成功
     */
    boolean saveOrUpdateToken(TokenMetadata tokenMetadata);
}

