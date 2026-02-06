package com.example.controller;

import com.example.common.Result;
import com.example.service.SwapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 代币兑换 Controller
 */
@Tag(name = "代币兑换", description = "DEX 兑换相关接口")
@RestController
@RequestMapping("/api/swap")
public class SwapController {
    
    @Autowired
    private SwapService swapService;
    
    @Operation(summary = "获取兑换报价", description = "获取代币兑换的实时报价")
    @GetMapping("/quote")
    public Result<Map<String, Object>> getSwapQuote(
            @RequestParam String chainType,
            @RequestParam String fromToken,
            @RequestParam String toToken,
            @RequestParam String amount
    ) {
        Map<String, Object> quote = swapService.getSwapQuote(chainType, fromToken, toToken, amount);
        return Result.success(quote);
    }
    
    @Operation(summary = "构建兑换交易", description = "构建兑换交易数据，供客户端签名")
    @PostMapping("/build")
    public Result<Map<String, Object>> buildSwapTransaction(
            @RequestParam String chainType,
            @RequestParam String fromToken,
            @RequestParam String toToken,
            @RequestParam String amount,
            @RequestParam String fromAddress,
            @RequestParam(defaultValue = "1") String slippage
    ) {
        Map<String, Object> tx = swapService.buildSwapTransaction(
                chainType, fromToken, toToken, amount, fromAddress, slippage
        );
        return Result.success(tx);
    }
    
    @Operation(summary = "获取支持的代币", description = "获取指定链上支持兑换的代币列表")
    @GetMapping("/tokens")
    public Result<Map<String, Object>> getSupportedTokens(
            @RequestParam String chainType
    ) {
        Map<String, Object> tokens = swapService.getSupportedTokens(chainType);
        return Result.success(tokens);
    }
}

