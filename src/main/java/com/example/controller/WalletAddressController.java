package com.example.controller;

import com.example.common.Result;
import com.example.entity.dto.AddWalletAddressRequest;
import com.example.entity.po.UserWalletAddress;
import com.example.service.WalletAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 钱包地址管理 Controller
 */
@Tag(name = "钱包地址", description = "钱包地址管理相关接口")
@RestController
@RequestMapping("/api/wallet-address")
public class WalletAddressController {
    
    @Autowired
    private WalletAddressService walletAddressService;
    
    @Operation(summary = "添加监听地址", description = "添加钱包地址到监听列表")
    @PostMapping("/add")
    public Result<Boolean> addWatchAddress(@RequestBody AddWalletAddressRequest request) {
        boolean success = walletAddressService.addWatchAddress(
                request.getAddress(),
                request.getChainType(),
                request.getLabel(),
                null // userId 可以从 token 中获取
        );
        return Result.success(success);
    }
    
    @Operation(summary = "移除监听地址", description = "从监听列表中移除地址")
    @DeleteMapping("/remove")
    public Result<Boolean> removeWatchAddress(
            @RequestParam String address,
            @RequestParam String chainType
    ) {
        boolean success = walletAddressService.removeWatchAddress(address, chainType);
        return Result.success(success);
    }
    
    @Operation(summary = "获取地址余额", description = "查询地址的余额信息")
    @GetMapping("/balance")
    public Result<Map<String, Object>> getAddressBalance(
            @RequestParam String address,
            @RequestParam String chainType
    ) {
        Map<String, Object> balance = walletAddressService.getAddressBalance(address, chainType);
        return Result.success(balance);
    }
    
    @Operation(summary = "获取监听地址列表", description = "获取所有监听地址列表（可按链类型筛选）")
    @GetMapping("/list")
    public Result<List<UserWalletAddress>> getAddressList(
            @RequestParam(required = false) String chainType
    ) {
        List<UserWalletAddress> addresses = walletAddressService.getWatchingAddresses(chainType);
        return Result.success(addresses);
    }
}

