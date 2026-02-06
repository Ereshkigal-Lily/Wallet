package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.po.Wallet;
import com.example.entity.po.WalletToken;
import com.example.mapper.WalletTokenMapper;
import com.example.service.AssetService;
import com.example.service.ChainService;
import com.example.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetBalance;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * 资产服务实现类
 */
@Slf4j
@Service
public class AssetServiceImpl implements AssetService {

    @Autowired
    private ChainService chainService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletTokenMapper walletTokenMapper;

    private static final int NATIVE_TOKEN_DECIMALS = 18;

    @Override
    public Map<String, Object> getWalletAssets(Long walletId) {
        Wallet wallet = walletService.getWalletById(walletId);
        if (wallet == null) {
            throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
        }

        try {
            Map<String, Object> assets = new HashMap<>();
            assets.put("walletId", walletId);
            assets.put("address", wallet.getAddress());
            assets.put("chainType", wallet.getChainType());

            // 获取原生代币余额
            BigDecimal nativeBalance = getNativeTokenBalance(wallet.getChainType(), wallet.getAddress());
            assets.put("nativeTokenBalance", nativeBalance);

            // 从数据库查询用户添加的Token列表
            List<Map<String, Object>> tokens = new ArrayList<>();
            List<WalletToken> walletTokens = walletTokenMapper.selectVisibleByWalletId(walletId);

            log.info("查询到钱包 {} 有 {} 个Token", walletId, walletTokens.size());

            for (WalletToken walletToken : walletTokens) {
                try {
                    Map<String, Object> tokenInfo = new HashMap<>();
                    tokenInfo.put("id", walletToken.getId());
                    tokenInfo.put("tokenContractAddress", walletToken.getTokenContractAddress());
                    tokenInfo.put("tokenSymbol", walletToken.getTokenSymbol());
                    tokenInfo.put("tokenName", walletToken.getTokenName());
                    tokenInfo.put("decimals", walletToken.getDecimals());
                    tokenInfo.put("logoUrl", walletToken.getLogoUrl());

                    // 实时查询Token余额
                    try {
                        Map<String, Object> balanceInfo = getTokenBalance(
                                wallet.getChainType(),
                                wallet.getAddress(),
                                walletToken.getTokenContractAddress()
                        );
                        tokenInfo.put("balance", balanceInfo.get("balance"));
                    } catch (Exception e) {
                        log.warn("查询Token余额失败: {} - {}", walletToken.getTokenSymbol(), e.getMessage());
                        // 余额查询失败时，返回0
                        tokenInfo.put("balance", BigDecimal.ZERO);
                    }

                    tokens.add(tokenInfo);

                } catch (Exception e) {
                    log.error("处理Token失败: {}", walletToken.getTokenSymbol(), e);
                }
            }

            assets.put("tokens", tokens);
            assets.put("tokenCount", tokens.size());

            return assets;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResponseCodeEnum.ASSET_QUERY_FAILED, e.getMessage());
        }
    }

    @Override
    public BigDecimal getNativeTokenBalance(String chainType, String address) {
        log.info("查询原生币余额: chainType={}, address={}", chainType, address);
        
        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            EthGetBalance balanceResponse = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST).sendAsync().get();
            BigInteger balanceWei = balanceResponse.getBalance();
            
            // 转换为小数，考虑18位小数
            BigDecimal balance = new BigDecimal(balanceWei).divide(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS), 18, RoundingMode.HALF_UP);
            log.info("原生币余额查询成功: chainType={}, address={}, balance={} ETH", 
                    chainType, address, balance);
            return balance;
        } catch (Exception e) {
            log.error("原生币余额查询失败: chainType={}, address={} - {}", 
                    chainType, address, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TOKEN_BALANCE_QUERY_FAILED, e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTokenBalance(String chainType, String address, String tokenContractAddress) {
        log.info("查询Token余额: chainType={}, address={}, contract={}", 
                chainType, address, tokenContractAddress);
        
        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            com.example.contract.ERC20Contract erc20 = new com.example.contract.ERC20Contract(web3j, tokenContractAddress);
            BigInteger balanceRaw = erc20.balanceOf(address);
            BigInteger decimals = erc20.decimals();
            
            // 转换为可读格式
            BigDecimal balance = new BigDecimal(balanceRaw)
                    .divide(BigDecimal.TEN.pow(decimals.intValue()), decimals.intValue(), RoundingMode.HALF_DOWN);
            
            Map<String, Object> balanceInfo = new HashMap<>();
            balanceInfo.put("tokenContractAddress", tokenContractAddress);
            balanceInfo.put("balance", balance);
            balanceInfo.put("balanceRaw", balanceRaw.toString());
            balanceInfo.put("decimals", decimals.intValue());
            
            log.info("Token余额查询成功: {} - {} - balance={}", chainType, tokenContractAddress, balance);
            
            return balanceInfo;
        } catch (Exception e) {
            log.error("Token余额查询失败: {} - {} - {}", chainType, tokenContractAddress, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TOKEN_BALANCE_QUERY_FAILED, 
                    "查询Token余额失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getTokenList(Long walletId) {
        try {
            // 验证钱包是否存在
            Wallet wallet = walletService.getWalletById(walletId);
            if (wallet == null) {
                throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
            }
            
            // 从数据库查询Token列表
            List<WalletToken> tokens = walletTokenMapper.selectVisibleByWalletId(walletId);
            
            // 转换为Map格式返回
            List<Map<String, Object>> result = new ArrayList<>();
            for (WalletToken token : tokens) {
                Map<String, Object> tokenInfo = new HashMap<>();
                tokenInfo.put("id", token.getId());
                tokenInfo.put("walletId", token.getWalletId());
                tokenInfo.put("chainType", token.getChainType());
                tokenInfo.put("tokenContractAddress", token.getTokenContractAddress());
                tokenInfo.put("tokenSymbol", token.getTokenSymbol());
                tokenInfo.put("tokenName", token.getTokenName());
                tokenInfo.put("decimals", token.getDecimals());
                tokenInfo.put("logoUrl", token.getLogoUrl());
                tokenInfo.put("isVisible", token.getIsVisible());
                tokenInfo.put("sortOrder", token.getSortOrder());
                tokenInfo.put("createdTime", token.getCreatedTime());
                
                result.add(tokenInfo);
            }
            
            log.info("查询Token列表成功: walletId={}, count={}", walletId, result.size());
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询Token列表失败: walletId={} - {}", walletId, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.ASSET_QUERY_FAILED, 
                    "查询Token列表失败: " + e.getMessage());
        }
    }

    @Override
    public boolean addToken(Long walletId, String tokenContractAddress, String tokenSymbol, int decimals) {
        try {
            // 验证钱包是否存在
            Wallet wallet = walletService.getWalletById(walletId);
            if (wallet == null) {
                throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
            }
            
            // 标准化合约地址（转小写）
            String normalizedAddress = tokenContractAddress.toLowerCase();
            
            // 检查Token是否已存在
            WalletToken existingToken = walletTokenMapper.selectByWalletAndContract(
                    walletId, wallet.getChainType(), normalizedAddress);
            
            if (existingToken != null) {
                // 如果Token已存在但被隐藏，则重新显示
                if (existingToken.getIsVisible() == 0) {
                    walletTokenMapper.updateVisibility(
                            existingToken.getId(), 
                            walletId, 
                            1, 
                            new java.util.Date());
                    log.info("Token已存在，重新显示: walletId={}, tokenId={}", walletId, existingToken.getId());
                    return true;
                }
                throw new BusinessException(ResponseCodeEnum.TOKEN_ALREADY_EXISTS, 
                        "Token已存在: " + tokenSymbol);
            }
            
            // 尝试从区块链获取Token元数据（如果提供的信息不完整）
            String tokenName = tokenSymbol;  // 默认使用symbol作为name
            try {
                Map<String, Object> metadata = getTokenMetadata(wallet.getChainType(), normalizedAddress);
                tokenName = (String) metadata.get("name");
                tokenSymbol = (String) metadata.get("symbol");
                decimals = (Integer) metadata.get("decimals");
                log.info("从区块链获取Token元数据: name={}, symbol={}, decimals={}", tokenName, tokenSymbol, decimals);
            } catch (Exception e) {
                log.warn("获取Token元数据失败，使用提供的参数: {}", e.getMessage());
            }
            
            // 创建新Token记录
            WalletToken newToken = new WalletToken();
            newToken.setWalletId(walletId);
            newToken.setChainType(wallet.getChainType());
            newToken.setTokenContractAddress(normalizedAddress);
            newToken.setTokenSymbol(tokenSymbol);
            newToken.setTokenName(tokenName);
            newToken.setDecimals(decimals);
            newToken.setIsVisible(1);
            newToken.setSortOrder(0);
            newToken.setCreatedTime(new java.util.Date());
            newToken.setUpdatedTime(new java.util.Date());
            
            // 保存到数据库
            Integer rows = walletTokenMapper.insertToken(newToken);
            
            if (rows != null && rows > 0) {
                log.info("添加Token成功: walletId={}, tokenId={}, symbol={}", 
                        walletId, newToken.getId(), tokenSymbol);
                return true;
            }
            
            return false;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("添加Token失败: walletId={}, contract={} - {}", 
                    walletId, tokenContractAddress, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TOKEN_ADD_FAILED, 
                    "添加Token失败: " + e.getMessage());
        }
    }

    @Override
    public boolean hideToken(Long walletId, Long tokenId) {
        try {
            // 验证钱包是否存在
            Wallet wallet = walletService.getWalletById(walletId);
            if (wallet == null) {
                throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
            }
            
            // 更新Token状态为隐藏
            Integer rows = walletTokenMapper.updateVisibility(
                    tokenId, 
                    walletId, 
                    0,  // 0表示隐藏
                    new java.util.Date());
            
            if (rows != null && rows > 0) {
                log.info("隐藏Token成功: walletId={}, tokenId={}", walletId, tokenId);
                return true;
            }
            
            log.warn("隐藏Token失败，Token不存在: walletId={}, tokenId={}", walletId, tokenId);
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "Token不存在");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("隐藏Token失败: walletId={}, tokenId={} - {}", 
                    walletId, tokenId, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TOKEN_HIDE_FAILED, 
                    "隐藏Token失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTokenMetadata(String chainType, String tokenContractAddress) {
        log.info("查询Token元数据: chainType={}, contract={}", chainType, tokenContractAddress);
        
        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            com.example.contract.ERC20Contract erc20 = new com.example.contract.ERC20Contract(web3j, tokenContractAddress);
            String name = erc20.name();
            String symbol = erc20.symbol();
            BigInteger decimals = erc20.decimals();
            
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("name", name);
            metadata.put("symbol", symbol);
            metadata.put("decimals", decimals.intValue());
            metadata.put("contractAddress", tokenContractAddress);
            
            log.info("Token元数据查询成功: {} - name={}, symbol={}, decimals={}", 
                    tokenContractAddress, name, symbol, decimals);
            
            return metadata;
        } catch (Exception e) {
            log.error("Token元数据查询失败: {} - {}", tokenContractAddress, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TOKEN_METADATA_QUERY_FAILED, 
                    "查询Token元数据失败: " + e.getMessage());
        }
    }
}