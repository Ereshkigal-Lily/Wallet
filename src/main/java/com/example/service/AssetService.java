package com.example.service;

import org.web3j.protocol.core.methods.response.EthGetBalance;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AssetService {
    Map<String, Object> getWalletAssets(Long walletId);

    BigDecimal getNativeTokenBalance(String chainType, String address);

    Map<String, Object> getTokenBalance(String chainType, String address, String tokenContractAddress);

    List<Map<String, Object>> getTokenList(Long walletId);

    boolean addToken(Long walletId, String tokenContractAddress, String tokenSymbol, int decimals);

    boolean hideToken(Long walletId, Long tokenId);

    Map<String, Object> getTokenMetadata(String chainType, String tokenContractAddress);
}