package com.example.service;

import org.web3j.protocol.Web3j;

import java.util.List;
import java.util.Map;

public interface ChainService {
    Web3j getWeb3j(String chainType);
    Map<String, Object> getChainInfo(String chainType);
    List<Map<String, Object>> getSupportedChains();
    boolean isChainSupported(String chainType);
}