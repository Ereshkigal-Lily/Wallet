package com.example.service;

import com.example.entity.po.Transaction;

import java.util.List;
import java.util.Map;

public interface TransactionService {
    Map<String, Object> buildTransaction(Long walletId, String toAddress, String amount, String tokenContractAddress);

    Map<String, Object> estimateGas(String chainType, String fromAddress, String toAddress, String amount, String tokenContractAddress);

    String broadcastTransaction(String chainType, String signedTransaction);

    Map<String, Object> getTransactionStatus(String chainType, String txHash);

    List<Transaction> getTransactionHistory(Long walletId);

    Transaction getTransactionById(Long transactionId);

    Transaction getTransactionByTxHash(String txHash);
}