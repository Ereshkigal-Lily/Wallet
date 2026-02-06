package com.example.service.impl;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.contract.ERC20Contract;
import com.example.entity.po.Transaction;
import com.example.entity.po.Wallet;
import com.example.mapper.TransactionMapper;
import com.example.service.ChainService;
import com.example.service.TransactionService;
import com.example.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.*;
import org.web3j.utils.Numeric;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.*;

/**
 * 交易服务实现类
 */
@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private TransactionMapper transactionMapper;

    @Autowired
    private WalletService walletService;

    @Autowired
    private ChainService chainService;

    // 常量定义
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final int NATIVE_TOKEN_DECIMALS = 18;


    @Override
    public Map<String, Object> buildTransaction(Long walletId, String toAddress, String amount, String tokenContractAddress) {
        log.info("构建交易请求: walletId={}, toAddress={}, amount={}, tokenContractAddress={}",
                walletId, toAddress, amount, tokenContractAddress);

        try {
            // 1. 验证钱包
            Wallet wallet = walletService.getWalletById(walletId);
            if (wallet == null) {
                throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
            }

            // 2. 验证参数
            if (toAddress == null || toAddress.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "接收地址不能为空");
            }
            if (amount == null || amount.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "转账金额不能为空");
            }

            // 3. 获取 Web3j 实例
            Web3j web3j = chainService.getWeb3j(wallet.getChainType());

            // 4. 区分原生币转账和 ERC20 转账
            boolean isNativeTransfer = (tokenContractAddress == null || tokenContractAddress.isEmpty());

            Map<String, Object> transactionInfo = new HashMap<>();
            transactionInfo.put("fromAddress", wallet.getAddress());
            transactionInfo.put("toAddress", toAddress);
            transactionInfo.put("amount", amount);
            transactionInfo.put("chainType", wallet.getChainType());
            transactionInfo.put("isNativeTransfer", isNativeTransfer);

            // 5. 获取当前 nonce
            EthGetTransactionCount ethGetTransactionCount = web3j
                    .ethGetTransactionCount(wallet.getAddress(), DefaultBlockParameterName.PENDING)
                    .sendAsync()
                    .get();
            BigInteger nonce = ethGetTransactionCount.getTransactionCount();
            transactionInfo.put("nonce", nonce.toString());

            // 6. 获取当前 Gas 价格
            EthGasPrice ethGasPrice = web3j.ethGasPrice().sendAsync().get();
            BigInteger gasPrice = ethGasPrice.getGasPrice();
            transactionInfo.put("gasPrice", gasPrice.toString());

            // 7. 估算 Gas（使用模拟数据方法）
            Map<String, Object> gasEstimate = estimateGas(
                    wallet.getChainType(),
                    wallet.getAddress(),
                    toAddress,
                    amount,
                    tokenContractAddress
            );
            transactionInfo.put("gasEstimate", gasEstimate);
            transactionInfo.put("gasLimit", gasEstimate.get("gasLimit"));

            // 8. 计算手续费
            BigInteger gasLimit = new BigInteger(gasEstimate.get("gasLimit").toString());
            BigInteger gasCost = gasLimit.multiply(gasPrice);
            BigDecimal gasCostEth = new BigDecimal(gasCost)
                    .divide(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS), NATIVE_TOKEN_DECIMALS, RoundingMode.HALF_UP);
            transactionInfo.put("gasCost", gasCost.toString());
            transactionInfo.put("gasCostFormatted", gasCostEth.toString());

            // 9. 如果是 ERC20 转账，添加编码后的数据
            if (!isNativeTransfer) {
                ERC20Contract erc20 = new ERC20Contract(web3j, tokenContractAddress);
                BigInteger decimals = erc20.decimals();
                BigInteger amountInWei = new BigDecimal(amount)
                        .multiply(BigDecimal.TEN.pow(decimals.intValue()))
                        .toBigInteger();

                String data = erc20.encodeTransfer(toAddress, amountInWei);
                transactionInfo.put("data", data);
                transactionInfo.put("tokenContractAddress", tokenContractAddress);
                transactionInfo.put("decimals", decimals.intValue());

                // ERC20 转账实际接收地址是合约地址
                transactionInfo.put("actualToAddress", tokenContractAddress);
            } else {
                // 原生币转账金额转换为 Wei
                BigInteger amountInWei = new BigDecimal(amount)
                        .multiply(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS))
                        .toBigInteger();
                transactionInfo.put("value", amountInWei.toString());
                transactionInfo.put("actualToAddress", toAddress);
            }

            log.info("构建交易成功: walletId={}, toAddress={}, amount={}, isNative={}",
                    walletId, toAddress, amount, isNativeTransfer);

            return transactionInfo;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("构建交易失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_BUILD_FAILED,
                    "构建交易失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> estimateGas(String chainType, String fromAddress, String toAddress,
                                           String amount, String tokenContractAddress) {
        log.info("Gas 估算请求: chainType={}, fromAddress={}, toAddress={}, amount={}, tokenContractAddress={}",
                chainType, fromAddress, toAddress, amount, tokenContractAddress);

        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            Map<String, Object> gasInfo = new HashMap<>();

            // 区分原生币转账和 ERC20 转账
            boolean isNativeTransfer = (tokenContractAddress == null || tokenContractAddress.isEmpty());

            BigInteger gasLimit;
            org.web3j.protocol.core.methods.request.Transaction transaction;

            if (isNativeTransfer) {
                // 原生币转账
                BigInteger amountInWei = new BigDecimal(amount)
                        .multiply(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS))
                        .toBigInteger();
                
                transaction = org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                        fromAddress, toAddress, Numeric.toHexStringWithPrefix(amountInWei));
                
                EthEstimateGas estimateGas = web3j.ethEstimateGas(transaction).sendAsync().get();
                gasLimit = estimateGas.getAmountUsed();
                log.debug("原生币转账 Gas 估算: {}", gasLimit);

            } else {
                // ERC20 转账
                ERC20Contract erc20 = new ERC20Contract(web3j, tokenContractAddress);
                BigInteger decimals = erc20.decimals();
                BigInteger amountInWei = new BigDecimal(amount)
                        .multiply(BigDecimal.TEN.pow(decimals.intValue()))
                        .toBigInteger();
                
                String data = erc20.encodeTransfer(toAddress, amountInWei);
                
                transaction = org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                        fromAddress, tokenContractAddress, data);
                
                EthEstimateGas estimateGas = web3j.ethEstimateGas(transaction).sendAsync().get();
                gasLimit = estimateGas.getAmountUsed();
                // 增加 20% 作为安全边际
                gasLimit = gasLimit.multiply(BigInteger.valueOf(120)).divide(BigInteger.valueOf(100));
                log.debug("ERC20 转账 Gas 估算: {} (含20%安全边际)", gasLimit);
            }

            // 获取 Gas 价格
            EthGasPrice ethGasPrice = web3j.ethGasPrice().sendAsync().get();
            BigInteger gasPrice = ethGasPrice.getGasPrice();
            log.debug("Gas Price: {} Wei ({} Gwei)", gasPrice, gasPrice.divide(BigInteger.valueOf(1_000_000_000L)));

            // 计算 Gas 费用
            BigInteger gasCost = gasLimit.multiply(gasPrice);
            BigDecimal gasCostEth = new BigDecimal(gasCost)
                    .divide(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS), NATIVE_TOKEN_DECIMALS, RoundingMode.HALF_UP);

            gasInfo.put("gasLimit", gasLimit.toString());
            gasInfo.put("gasPrice", gasPrice.toString());
            gasInfo.put("gasCost", gasCost.toString());
            gasInfo.put("gasCostFormatted", gasCostEth.toString());
            gasInfo.put("isNativeTransfer", isNativeTransfer);
            gasInfo.put("chainType", chainType);

            log.info("Gas 估算成功: gasLimit={}, gasPrice={} Gwei, gasCost={} ETH",
                    gasLimit, gasPrice.divide(BigInteger.valueOf(1_000_000_000L)), gasCostEth);

            return gasInfo;

        } catch (Exception e) {
            log.error("Gas 估算失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.GAS_ESTIMATE_FAILED,
                    "Gas 估算失败: " + e.getMessage());
        }
    }


    @Override
    public String broadcastTransaction(String chainType, String signedTransaction) {
        log.info("广播交易请求: chainType={}, signedTransaction长度={}",
                chainType, signedTransaction != null ? signedTransaction.length() : 0);

        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            
            // 广播签名后的交易
            EthSendTransaction ethSendTransaction = web3j
                    .ethSendRawTransaction(signedTransaction)
                    .sendAsync()
                    .get();

            if (ethSendTransaction.hasError()) {
                String errorMsg = ethSendTransaction.getError().getMessage();
                log.error("交易广播失败: {}", errorMsg);
                throw new BusinessException(ResponseCodeEnum.TRANSACTION_BROADCAST_FAILED,
                        "交易广播失败: " + errorMsg);
            }

            String txHash = ethSendTransaction.getTransactionHash();

            log.info("交易广播成功: txHash={}", txHash);

            return txHash;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("交易广播失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_BROADCAST_FAILED,
                    "交易广播失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTransactionStatus(String chainType, String txHash) {
        log.info("查询交易状态: chainType={}, txHash={}", chainType, txHash);

        try {
            Web3j web3j = chainService.getWeb3j(chainType);
            Map<String, Object> statusInfo = new HashMap<>();

            // 查询交易回执
            EthGetTransactionReceipt receipt = web3j
                    .ethGetTransactionReceipt(txHash)
                    .sendAsync()
                    .get();

            if (receipt.getTransactionReceipt().isPresent()) {
                // 交易已确认
                org.web3j.protocol.core.methods.response.TransactionReceipt txReceipt = receipt.getTransactionReceipt().get();
                
                statusInfo.put("status", txReceipt.getStatus().equals("0x1") ? STATUS_SUCCESS : STATUS_FAILED);
                statusInfo.put("txHash", txHash);
                statusInfo.put("blockNumber", txReceipt.getBlockNumber().toString());
                statusInfo.put("blockHash", txReceipt.getBlockHash());
                statusInfo.put("gasUsed", txReceipt.getGasUsed().toString());
                statusInfo.put("from", txReceipt.getFrom());
                statusInfo.put("to", txReceipt.getTo());
                statusInfo.put("contractAddress", txReceipt.getContractAddress());

                // 获取交易详情以获取 gasPrice
                EthTransaction ethTransaction = web3j.ethGetTransactionByHash(txHash).sendAsync().get();
                if (ethTransaction.getTransaction().isPresent()) {
                    org.web3j.protocol.core.methods.response.Transaction transaction = ethTransaction.getTransaction().get();
                    BigInteger gasPrice = transaction.getGasPrice();
                    BigInteger gasUsed = txReceipt.getGasUsed();
                    BigInteger fee = gasPrice.multiply(gasUsed);

                    BigDecimal feeEth = new BigDecimal(fee)
                            .divide(BigDecimal.TEN.pow(NATIVE_TOKEN_DECIMALS), NATIVE_TOKEN_DECIMALS, RoundingMode.HALF_UP);

                    statusInfo.put("gasPrice", gasPrice.toString());
                    statusInfo.put("fee", fee.toString());
                    statusInfo.put("feeFormatted", feeEth.toString());
                }

                log.info("查询交易状态成功: txHash={}, status={}", txHash, statusInfo.get("status"));

            } else {
                // 交易还在 pending 状态，查询交易是否存在
                EthTransaction ethTransaction = web3j.ethGetTransactionByHash(txHash).sendAsync().get();
                if (ethTransaction.getTransaction().isPresent()) {
                    statusInfo.put("status", STATUS_PENDING);
                    statusInfo.put("txHash", txHash);
                    log.info("交易处于 pending 状态: txHash={}", txHash);
                } else {
                    statusInfo.put("status", STATUS_FAILED);
                    statusInfo.put("txHash", txHash);
                    log.warn("交易不存在: txHash={}", txHash);
                }
            }

            return statusInfo;

        } catch (Exception e) {
            log.error("查询交易状态失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_QUERY_FAILED,
                    "查询交易状态失败: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> getTransactionHistory(Long walletId) {
        log.info("查询交易历史: walletId={}", walletId);

        try {
            // 验证钱包是否存在
            Wallet wallet = walletService.getWalletById(walletId);
            if (wallet == null) {
                throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND);
            }

            List<Transaction> transactions = transactionMapper.selectByWalletId(walletId);

            log.info("查询交易历史成功: walletId={}, count={}", walletId, transactions.size());

            return transactions;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询交易历史失败: walletId={} - {}", walletId, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_QUERY_FAILED,
                    "查询交易历史失败: " + e.getMessage());
        }
    }

    @Override
    public Transaction getTransactionById(Long transactionId) {
        log.info("查询交易详情: transactionId={}", transactionId);

        try {
            Transaction transaction = transactionMapper.selectById(transactionId);

            if (transaction == null) {
                log.warn("交易不存在: transactionId={}", transactionId);
                throw new BusinessException(ResponseCodeEnum.TRANSACTION_NOT_FOUND);
            }

            log.info("查询交易成功: transactionId={}, txHash={}, walletId={}",
                    transactionId, transaction.getTxHash(), transaction.getWalletId());

            return transaction;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询交易失败: transactionId={} - {}", transactionId, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_QUERY_FAILED,
                    "查询交易失败: " + e.getMessage());
        }
    }

    @Override
    public Transaction getTransactionByTxHash(String txHash) {
        log.info("根据交易哈希查询交易: txHash={}", txHash);

        try {
            if (txHash == null || txHash.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "交易哈希不能为空");
            }

            Transaction transaction = transactionMapper.selectByTxHash(txHash);

            if (transaction == null) {
                log.warn("交易不存在: txHash={}", txHash);
                throw new BusinessException(ResponseCodeEnum.TRANSACTION_NOT_FOUND);
            }

            log.info("查询交易成功: txHash={}, transactionId={}, walletId={}",
                    txHash, transaction.getId(), transaction.getWalletId());

            return transaction;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询交易失败: txHash={} - {}", txHash, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.TRANSACTION_QUERY_FAILED,
                    "查询交易失败: " + e.getMessage());
        }
    }

    /**
     * 保存交易记录到数据库
     *
     * @param walletId        钱包ID
     * @param txHash          交易哈希
     * @param transactionInfo 交易信息
     * @return 交易记录
     */
    public Transaction saveTransaction(Long walletId, String txHash, Map<String, Object> transactionInfo) {
        log.info("保存交易记录: walletId={}, txHash={}", walletId, txHash);

        try {
            Transaction transaction = new Transaction();
            transaction.setWalletId(walletId);
            transaction.setTxHash(txHash);
            transaction.setChainType((String) transactionInfo.get("chainType"));
            transaction.setFromAddress((String) transactionInfo.get("fromAddress"));
            transaction.setToAddress((String) transactionInfo.get("toAddress"));
            transaction.setAmount((String) transactionInfo.get("amount"));
            transaction.setGasPrice((String) transactionInfo.get("gasPrice"));
            transaction.setGasLimit((String) transactionInfo.get("gasLimit"));
            transaction.setNonce(Long.valueOf((String) transactionInfo.get("nonce")));
            transaction.setStatus(STATUS_PENDING);
            transaction.setCreatedTime(new Date());
            transaction.setUpdatedTime(new Date());

            // 如果是 ERC20 转账
            if (transactionInfo.containsKey("tokenContractAddress")) {
                transaction.setTokenContractAddress((String) transactionInfo.get("tokenContractAddress"));
                if (transactionInfo.containsKey("tokenSymbol")) {
                    transaction.setTokenSymbol((String) transactionInfo.get("tokenSymbol"));
                }
            }

            Integer rows = transactionMapper.insertTransaction(transaction);

            if (rows != null && rows > 0) {
                log.info("保存交易记录成功: txHash={}, transactionId={}", txHash, transaction.getId());
                return transaction;
            }

            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR, "保存交易记录失败");

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存交易记录失败: txHash={} - {}", txHash, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "保存交易记录失败: " + e.getMessage());
        }
    }

    /**
     * 更新交易状态
     *
     * @param txHash     交易哈希
     * @param statusInfo 状态信息
     */
    public void updateTransactionStatus(String txHash, Map<String, Object> statusInfo) {
        log.info("更新交易状态: txHash={}, status={}", txHash, statusInfo.get("status"));

        try {
            String status = (String) statusInfo.get("status");
            String gasUsed = statusInfo.containsKey("gasUsed") ? (String) statusInfo.get("gasUsed") : null;
            String fee = statusInfo.containsKey("fee") ? (String) statusInfo.get("fee") : null;
            Long blockNumber = statusInfo.containsKey("blockNumber") ?
                    Long.valueOf((String) statusInfo.get("blockNumber")) : null;

            Integer rows = transactionMapper.updateTransactionStatus(
                    txHash,
                    status,
                    gasUsed,
                    fee,
                    blockNumber,
                    null,  // blockTimestamp 可以从区块信息获取
                    new Date()
            );

            if (rows != null && rows > 0) {
                log.info("更新交易状态成功: txHash={}, status={}", txHash, status);
            } else {
                log.warn("交易不存在，无法更新状态: txHash={}", txHash);
            }

        } catch (Exception e) {
            log.error("更新交易状态失败: txHash={} - {}", txHash, e.getMessage(), e);
            // 不抛出异常，允许静默失败
        }
    }
}
