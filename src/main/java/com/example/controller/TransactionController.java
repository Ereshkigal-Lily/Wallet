package com.example.controller;

import com.example.common.Result;
import com.example.entity.dto.BroadcastTransactionRequest;
import com.example.entity.dto.EstimateGasRequest;
import com.example.entity.dto.TransactionBuildRequest;
import com.example.entity.po.Transaction;
import com.example.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 交易管理控制器
 * 处理交易的构建、广播、查询等操作（去中心化模式，无需登录）
 */
@Tag(name = "交易管理", description = "交易相关接口")
@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * 构建交易
     */
    @Operation(summary = "构建交易", description = "构建转账交易信息")
    @PostMapping("/build")
    public Result<Map<String, Object>> buildTransaction(@RequestBody TransactionBuildRequest request) {
        Map<String, Object> transactionInfo = transactionService.buildTransaction(
                request.getWalletId(),
                request.getToAddress(),
                request.getAmount(),
                request.getTokenContractAddress());
        return Result.success(transactionInfo);
    }

    /**
     * 估算Gas费用
     */
    @Operation(summary = "估算Gas", description = "估算交易所需的Gas费用")
    @PostMapping("/estimate-gas")
    public Result<Map<String, Object>> estimateGas(@RequestBody EstimateGasRequest request) {
        Map<String, Object> gasInfo = transactionService.estimateGas(
                request.getChainType(),
                request.getFromAddress(),
                request.getToAddress(),
                request.getAmount(),
                request.getTokenContractAddress());
        return Result.success(gasInfo);
    }

    /**
     * 广播交易
     */
    @Operation(summary = "广播交易", description = "广播签名后的交易到区块链网络")
    @PostMapping("/broadcast")
    public Result<String> broadcastTransaction(@RequestBody BroadcastTransactionRequest request) {
        String txHash = transactionService.broadcastTransaction(
                request.getChainType(),
                request.getSignedTransaction());
        return Result.success(txHash);
    }

    /**
     * 查询交易状态
     */
    @Operation(summary = "查询交易状态", description = "查询指定交易的状态")
    @GetMapping("/status")
    public Result<Map<String, Object>> getTransactionStatus(
            @RequestParam String chainType, 
            @RequestParam String txHash) {
        Map<String, Object> statusInfo = transactionService.getTransactionStatus(chainType, txHash);
        return Result.success(statusInfo);
    }

    /**
     * 获取交易历史
     */
    @Operation(summary = "获取交易历史", description = "获取指定钱包的交易历史记录")
    @GetMapping("/history/{walletId}")
    public Result<List<Transaction>> getTransactionHistory(@PathVariable Long walletId) {
        List<Transaction> transactions = transactionService.getTransactionHistory(walletId);
        return Result.success(transactions);
    }

    /**
     * 获取交易详情
     */
    @Operation(summary = "获取交易详情", description = "根据ID获取交易详情")
    @GetMapping("/{transactionId}")
    public Result<Transaction> getTransactionById(@PathVariable Long transactionId) {
        Transaction transaction = transactionService.getTransactionById(transactionId);
        return Result.success(transaction);
    }

    /**
     * 根据交易哈希获取交易
     */
    @Operation(summary = "根据交易哈希获取交易", description = "根据交易哈希获取交易详情")
    @GetMapping("/by-hash")
    public Result<Transaction> getTransactionByTxHash(@RequestParam String txHash) {
        Transaction transaction = transactionService.getTransactionByTxHash(txHash);
        return Result.success(transaction);
    }
}