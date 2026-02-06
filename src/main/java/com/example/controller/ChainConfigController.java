package com.example.controller;

import com.example.common.Result;
import com.example.entity.po.ChainConfig;
import com.example.service.ChainConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 区块链配置控制器
 * 管理支持的区块链网络配置（CRUD操作）
 */
@Tag(name = "链配置管理", description = "区块链配置增删改查接口")
@RestController
@RequestMapping("/api/chain/config")
public class ChainConfigController {
    
    @Autowired
    private ChainConfigService chainConfigService;
    
    /**
     * 获取所有启用的链配置
     */
    @Operation(summary = "获取所有启用的链", description = "返回所有已启用的区块链配置列表")
    @GetMapping("/list")
    public Result<List<ChainConfig>> getEnabledChains() {
        List<ChainConfig> chains = chainConfigService.getEnabledChains();
        return Result.success(chains);
    }
    
    /**
     * 根据链类型获取配置
     */
    @Operation(summary = "获取指定链配置", description = "根据链类型获取区块链配置详情")
    @GetMapping("/{chainType}")
    public Result<ChainConfig> getByChainType(
            @Parameter(description = "链类型", example = "ETH")
            @PathVariable String chainType) {
        ChainConfig chainConfig = chainConfigService.getByChainType(chainType);
        return Result.success(chainConfig);
    }
    
    /**
     * 创建链配置
     */
    @Operation(summary = "创建链配置", description = "添加新的区块链配置")
    @PostMapping
    public Result<ChainConfig> createChainConfig(@RequestBody ChainConfig chainConfig) {
        ChainConfig created = chainConfigService.createChainConfig(chainConfig);
        return Result.success(created);
    }
    
    /**
     * 更新链配置
     */
    @Operation(summary = "更新链配置", description = "修改已存在的区块链配置")
    @PutMapping("/{id}")
    public Result<ChainConfig> updateChainConfig(
            @Parameter(description = "配置ID")
            @PathVariable Long id,
            @RequestBody ChainConfig chainConfig) {
        ChainConfig updated = chainConfigService.updateChainConfig(id, chainConfig);
        return Result.success(updated);
    }
    
    /**
     * 启用/禁用链
     */
    @Operation(summary = "启用/禁用链", description = "切换区块链配置的启用状态")
    @PatchMapping("/{id}/enabled")
    public Result<String> updateChainEnabled(
            @Parameter(description = "配置ID")
            @PathVariable Long id,
            @Parameter(description = "是否启用：1-启用，0-禁用")
            @RequestParam Integer isEnabled) {
        chainConfigService.updateChainEnabled(id, isEnabled);
        return Result.success(isEnabled == 1 ? "链已启用" : "链已禁用");
    }
    
    /**
     * 删除链配置
     */
    @Operation(summary = "删除链配置", description = "删除指定的区块链配置")
    @DeleteMapping("/{id}")
    public Result<String> deleteChainConfig(
            @Parameter(description = "配置ID")
            @PathVariable Long id) {
        chainConfigService.deleteChainConfig(id);
        return Result.success("链配置删除成功");
    }
    
    /**
     * 检查链是否支持
     */
    @Operation(summary = "检查链是否支持", description = "检查指定的链类型是否已配置且启用")
    @GetMapping("/check/{chainType}")
    public Result<Boolean> isChainSupported(
            @Parameter(description = "链类型", example = "ETH")
            @PathVariable String chainType) {
        boolean supported = chainConfigService.isChainSupported(chainType);
        return Result.success(supported);
    }
}

