package com.example.controller;

import com.example.common.Result;
import com.example.service.TokenViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tokenview 区块链数据服务接口
 */
@Slf4j
@RestController
@RequestMapping("/api/tokenview")
@Tag(name = "Tokenview 服务", description = "Tokenview 区块链数据服务接口")
public class TokenViewController {

    @Autowired
    private TokenViewService tokenViewService;

    /**
     * 获取所有链的最新区块高度
     */
    @Operation(summary = "获取所有链最新区块高度", description = "从 Tokenview 获取所有支持链的最新区块高度")
    @GetMapping("/latest-heights")
    public Result<Map<String, String>> getLatestBlockHeights() {
        Map<String, String> heights = tokenViewService.getLatestBlockHeights();
        return Result.success(heights);
    }

    /**
     * 获取指定链的最新区块高度
     */
    @Operation(summary = "获取指定链最新区块高度", description = "获取指定链的最新区块高度")
    @GetMapping("/latest-height/{chainType}")
    public Result<Map<String, Object>> getLatestHeightForChain(@PathVariable String chainType) {
        Long height = tokenViewService.getLatestHeightForChain(chainType);

        Map<String, Object> result = new HashMap<>();
        result.put("chainType", chainType);
        result.put("latestHeight", height);
        result.put("success", height != null);

        return Result.success(result);
    }

    /**
     * 获取可用的链列表（排除高度为0的链）
     */
    @Operation(summary = "获取可用的链列表", description = "获取所有可用的链及其最新区块高度（排除高度为0的链）")
    @GetMapping("/available-chains")
    public Result<Map<String, Long>> getAvailableChains() {
        Map<String, Long> chains = tokenViewService.getAvailableChains();
        return Result.success(chains);
    }

    /**
     * 检查链是否同步
     */
    @Operation(summary = "检查链同步状态", description = "检查链的区块高度是否与 Tokenview 同步")
    @GetMapping("/sync-status/{chainType}")
    public Result<Map<String, Object>> checkSyncStatus(
            @PathVariable String chainType,
            @RequestParam Long localBlockHeight,
            @RequestParam(defaultValue = "10") int maxDiff) {

        boolean synced = tokenViewService.isChainSynced(chainType, localBlockHeight, maxDiff);
        Long latestHeight = tokenViewService.getLatestHeightForChain(chainType);

        Map<String, Object> result = new HashMap<>();
        result.put("chainType", chainType);
        result.put("localBlockHeight", localBlockHeight);
        result.put("latestHeight", latestHeight);
        result.put("synced", synced);
        result.put("maxDiff", maxDiff);
        if (latestHeight != null && localBlockHeight != null) {
            result.put("blockDiff", latestHeight - localBlockHeight);
        }

        return Result.success(result);
    }

    /**
     * 清除缓存
     */
    @Operation(summary = "清除缓存", description = "清除 Tokenview 区块高度缓存")
    @PostMapping("/cache/clear")
    public Result<String> clearCache() {
        tokenViewService.clearCache();
        return Result.success("缓存已清除");
    }

    /**
     * 健康检查
     */
    @Operation(summary = "健康检查", description = "检查 Tokenview 服务是否可用")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        boolean available = tokenViewService.isAvailable();
        Map<String, Object> result = new HashMap<>();
        result.put("available", available);
        result.put("service", "Tokenview");
        result.put("apiUrl", "https://services.tokenview.io/vipapi");
        return Result.success(result);
    }
}

