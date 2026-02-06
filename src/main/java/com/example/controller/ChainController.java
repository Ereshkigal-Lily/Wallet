package com.example.controller;

import com.example.common.Result;
import com.example.service.ChainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 区块链网络控制器
 * 处理区块链网络信息查询（去中心化模式，无需登录）
 */
@Tag(name = "区块链网络", description = "区块链网络相关接口")
@RestController
@RequestMapping("/api/chain")
public class ChainController {

    @Autowired
    private ChainService chainService;

    /**
     * 获取支持的链列表
     */
    @Operation(summary = "获取支持的链列表", description = "获取系统支持的所有区块链网络")
    @GetMapping("/supported")
    public Result<List<Map<String, Object>>> getSupportedChains() {
        List<Map<String, Object>> chains = chainService.getSupportedChains();
        return Result.success(chains);
    }

    /**
     * 获取链信息
     */
    @Operation(summary = "获取链信息", description = "根据链类型获取区块链网络信息")
    @GetMapping("/info/{chainType}")
    public Result<Map<String, Object>> getChainInfo(@PathVariable String chainType) {
        Map<String, Object> chainInfo = chainService.getChainInfo(chainType);
        return Result.success(chainInfo);
    }
}