package com.example.controller;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.common.Result;
import com.example.entity.po.Wallet;
import com.example.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 钱包地址配置控制器（去中心化模式）
 * 注意：钱包生成和私钥管理完全由客户端完成，后端仅提供地址配置服务
 */
@Tag(name = "钱包地址配置", description = "钱包地址配置接口（无需登录）")
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    /**
     * 添加钱包地址配置
     */
    @Operation(summary = "添加地址配置", description = "添加钱包地址到后端配置（可选功能，用于监听等）")
    @PostMapping("/config/add")
    public Result<Wallet> addConfig(
            @Parameter(description = "钱包地址") @RequestParam String address,
            @Parameter(description = "链类型") @RequestParam String chainType,
            @Parameter(description = "地址标签") @RequestParam(required = false) String label) {
        
        if (address == null || address.trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "地址不能为空");
        }
        if (chainType == null || chainType.trim().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "链类型不能为空");
        }
        
        Wallet wallet = walletService.addWalletConfig(address, chainType, label);
        return Result.success(wallet);
    }

    /**
     * 查询地址配置
     */
    @Operation(summary = "查询地址配置", description = "根据地址和链类型查询配置")
    @GetMapping("/config")
    public Result<Wallet> getConfig(
            @Parameter(description = "钱包地址") @RequestParam String address,
            @Parameter(description = "链类型") @RequestParam String chainType) {
        
        Wallet wallet = walletService.getWalletByAddress(address, chainType);
        if (wallet == null) {
            throw new BusinessException(ResponseCodeEnum.WALLET_NOT_FOUND, "地址配置不存在");
        }
        return Result.success(wallet);
    }

    /**
     * 更新地址标签
     */
    @Operation(summary = "更新地址标签", description = "修改地址的显示标签")
    @PutMapping("/config/label")
    public Result<Wallet> updateLabel(
            @Parameter(description = "钱包地址") @RequestParam String address,
            @Parameter(description = "链类型") @RequestParam String chainType,
            @Parameter(description = "新标签") @RequestParam String newLabel) {
        
        Wallet wallet = walletService.updateLabel(address, chainType, newLabel);
        return Result.success(wallet);
    }

    /**
     * 设置监听状态
     */
    @Operation(summary = "设置监听状态", description = "设置是否监听该地址的交易")
    @PutMapping("/config/watching")
    public Result<Boolean> updateWatchingStatus(
            @Parameter(description = "钱包地址") @RequestParam String address,
            @Parameter(description = "链类型") @RequestParam String chainType,
            @Parameter(description = "是否监听: 0-否, 1-是") @RequestParam Integer isWatching) {
        
        boolean success = walletService.updateWatchingStatus(address, chainType, isWatching);
        return Result.success(success);
    }

    /**
     * 删除地址配置
     */
    @Operation(summary = "删除地址配置", description = "删除地址配置（不影响客户端钱包）")
    @DeleteMapping("/config")
    public Result<Boolean> deleteConfig(
            @Parameter(description = "钱包地址") @RequestParam String address,
            @Parameter(description = "链类型") @RequestParam String chainType) {
        
        boolean success = walletService.deleteWalletConfig(address, chainType);
        return Result.success(success);
    }

    /**
     * 使用说明
     */
    @Operation(summary = "使用说明", description = "获取去中心化钱包的使用指南")
    @GetMapping("/info")
    public Result<String> info() {
        String message = "去中心化钱包模式说明：\n\n" +
                "1. 钱包生成：使用客户端（如 ethers.js）生成钱包，私钥和助记词仅存储在客户端\n" +
                "2. 后端配置：可选择将地址添加到后端，用于监听交易、设置标签等\n" +
                "3. 查询余额：使用 /api/wallet-address/balance 直接查询，无需先添加配置\n" +
                "4. 构建交易：使用 /api/transaction/build 构建交易数据\n" +
                "5. 签名交易：在客户端使用私钥签名交易\n" +
                "6. 广播交易：使用 /api/transaction/broadcast 广播已签名的交易\n\n" +
                "核心原则：私钥永不离开客户端，后端仅提供区块链数据服务";
        return Result.success(message);
    }

    /**
     * 健康检查
     */
    @Operation(summary = "健康检查", description = "检查服务状态")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("Wallet service is running (Decentralized Mode - No User System)");
    }
}
