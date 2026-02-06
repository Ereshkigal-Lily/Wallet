package com.example.controller;

import com.example.common.Result;
import com.example.entity.dto.AddTokenRequest;
import com.example.entity.dto.HideTokenRequest;
import com.example.service.AssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 资产管理控制器
 * 处理钱包资产查询、Token管理等操作
 */
@Tag(name = "资产管理", description = "资产管理相关接口")
@RestController
@RequestMapping("/api/asset")
public class AssetController {

    @Autowired
    private AssetService assetService;

    /**
     * 获取钱包资产
     */
    @Operation(summary = "获取钱包资产", description = "获取指定钱包的所有资产信息")
    @GetMapping("/wallet/{walletId}")
    public Result<Map<String, Object>> getWalletAssets(@PathVariable Long walletId) {
        Map<String, Object> assets = assetService.getWalletAssets(walletId);
        return Result.success(assets);
    }

    /**
     * 获取原生代币余额
     */
    @Operation(summary = "获取原生代币余额", description = "获取指定链上地址的原生代币余额")
    @GetMapping("/native-balance")
    public Result<String> getNativeTokenBalance(@RequestParam String chainType, @RequestParam String address) {
        String balance = assetService.getNativeTokenBalance(chainType, address).toString();
        return Result.success(balance);
    }

    /**
     * 获取Token余额
     */
    @Operation(summary = "获取Token余额", description = "获取指定链上地址的ERC20代币余额")
    @GetMapping("/token-balance")
    public Result<Map<String, Object>> getTokenBalance(
            @RequestParam String chainType, 
            @RequestParam String address, 
            @RequestParam String tokenContractAddress) {
        Map<String, Object> balanceInfo = assetService.getTokenBalance(chainType, address, tokenContractAddress);
        return Result.success(balanceInfo);
    }

    /**
     * 获取Token列表
     */
    @Operation(summary = "获取Token列表", description = "获取指定钱包的所有Token")
    @GetMapping("/token-list/{walletId}")
    public Result<List<Map<String, Object>>> getTokenList(@PathVariable Long walletId) {
        List<Map<String, Object>> tokens = assetService.getTokenList(walletId);
        return Result.success(tokens);
    }

    /**
     * 添加Token
     */
    @Operation(summary = "添加Token", description = "为钱包添加新的Token")
    @PostMapping("/add-token")
    public Result<Boolean> addToken(@RequestBody AddTokenRequest request) {
        boolean result = assetService.addToken(
                request.getWalletId(),
                request.getTokenContractAddress(),
                request.getTokenSymbol(),
                request.getDecimals());
        return Result.success(result);
    }

    /**
     * 隐藏Token
     */
    @Operation(summary = "隐藏Token", description = "隐藏钱包中的指定Token")
    @PostMapping("/hide-token")
    public Result<Boolean> hideToken(@RequestBody HideTokenRequest request) {
        boolean result = assetService.hideToken(
                request.getWalletId(),
                request.getTokenId());
        return Result.success(result);
    }

    /**
     * 获取Token元数据
     */
    @Operation(summary = "获取Token元数据", description = "获取指定链上Token合约的元数据")
    @GetMapping("/token-metadata")
    public Result<Map<String, Object>> getTokenMetadata(
            @RequestParam String chainType, 
            @RequestParam String tokenContractAddress) {
        Map<String, Object> metadata = assetService.getTokenMetadata(chainType, tokenContractAddress);
        return Result.success(metadata);
    }
}