package com.example.controller;

import com.example.common.Result;
import com.example.entity.dto.TokenInfoDTO;
import com.example.service.TokenMarketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 代币行情 Controller
 */
@Tag(name = "代币行情", description = "代币信息、价格、行情相关接口")
@RestController
@RequestMapping("/api/market")
public class TokenMarketController {
    
    @Autowired
    private TokenMarketService tokenMarketService;
    
    @Operation(summary = "获取热门代币", description = "获取热门代币列表及价格信息")
    @GetMapping("/hot-tokens")
    public Result<List<TokenInfoDTO>> getHotTokens(
            @RequestParam(required = false) String chainType
    ) {
        List<TokenInfoDTO> tokens = tokenMarketService.getHotTokens(chainType);
        return Result.success(tokens);
    }
    
    @Operation(summary = "搜索代币", description = "根据关键词搜索代币")
    @GetMapping("/search")
    public Result<List<TokenInfoDTO>> searchTokens(
            @RequestParam String keyword
    ) {
        List<TokenInfoDTO> tokens = tokenMarketService.searchTokens(keyword);
        return Result.success(tokens);
    }
    
    @Operation(summary = "获取代币价格", description = "获取指定代币的实时价格")
    @GetMapping("/price")
    public Result<Map<String, Object>> getTokenPrice(
            @RequestParam String chainType,
            @RequestParam(required = false) String contractAddress
    ) {
        Map<String, Object> price = tokenMarketService.getTokenPrice(chainType, contractAddress);
        return Result.success(price);
    }
    
    @Operation(summary = "获取代币详细信息", description = "获取代币的详细信息")
    @GetMapping("/token-info")
    public Result<TokenInfoDTO> getTokenInfo(
            @RequestParam String chainType,
            @RequestParam(required = false) String contractAddress
    ) {
        TokenInfoDTO tokenInfo = tokenMarketService.getTokenInfo(chainType, contractAddress);
        return Result.success(tokenInfo);
    }
}

