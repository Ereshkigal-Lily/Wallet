package com.example.controller;

import com.example.common.Result;
import com.example.rate.provider.FiatExchangeRateProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 法币汇率 Controller
 * 提供法币间汇率查询和转换功能
 */
@Tag(name = "法币汇率", description = "法币汇率查询接口（无需登录）")
@RestController
@RequestMapping("/api/fiat-rate")
public class FiatRateController {
    
    @Autowired
    private FiatExchangeRateProvider fiatExchangeRateProvider;
    
    /**
     * 获取 CNY/USD 汇率
     */
    @Operation(summary = "获取CNY/USD汇率", description = "获取人民币对美元的实时汇率")
    @GetMapping("/cny-usd")
    public Result<Map<String, Object>> getCnyUsdRate() {
        BigDecimal rate = fiatExchangeRateProvider.getCnyToUsdRate();
        
        Map<String, Object> result = new HashMap<>();
        result.put("baseCurrency", "USD");
        result.put("targetCurrency", "CNY");
        result.put("rate", rate);
        result.put("description", "1 USD = " + rate + " CNY");
        result.put("reverseRate", fiatExchangeRateProvider.getUsdToCnyRate());
        result.put("reverseDescription", "1 CNY = " + fiatExchangeRateProvider.getUsdToCnyRate() + " USD");
        
        return Result.success(result);
    }
    
    /**
     * 获取任意法币汇率
     */
    @Operation(summary = "获取法币汇率", description = "获取任意两种法币之间的汇率")
    @GetMapping("/rate")
    public Result<Map<String, Object>> getFiatRate(
            @Parameter(description = "基础货币", example = "USD") @RequestParam String from,
            @Parameter(description = "目标货币", example = "CNY") @RequestParam String to
    ) {
        BigDecimal rate = fiatExchangeRateProvider.getFiatRate(from, to);
        
        Map<String, Object> result = new HashMap<>();
        result.put("baseCurrency", from.toUpperCase());
        result.put("targetCurrency", to.toUpperCase());
        result.put("rate", rate);
        result.put("description", "1 " + from.toUpperCase() + " = " + rate + " " + to.toUpperCase());
        result.put("timestamp", System.currentTimeMillis());
        
        return Result.success(result);
    }
    
    /**
     * 货币转换
     */
    @Operation(summary = "货币转换", description = "将指定金额从一种法币转换为另一种法币")
    @GetMapping("/convert")
    public Result<Map<String, Object>> convertCurrency(
            @Parameter(description = "原货币", example = "USD") @RequestParam String from,
            @Parameter(description = "目标货币", example = "CNY") @RequestParam String to,
            @Parameter(description = "金额", example = "100") @RequestParam BigDecimal amount
    ) {
        BigDecimal rate = fiatExchangeRateProvider.getFiatRate(from, to);
        BigDecimal convertedAmount = fiatExchangeRateProvider.convert(from, to, amount);
        
        Map<String, Object> result = new HashMap<>();
        result.put("fromAmount", amount);
        result.put("fromCurrency", from.toUpperCase());
        result.put("toAmount", convertedAmount);
        result.put("toCurrency", to.toUpperCase());
        result.put("rate", rate);
        result.put("calculation", amount + " " + from.toUpperCase() + " × " + rate + " = " + convertedAmount + " " + to.toUpperCase());
        
        return Result.success(result);
    }
    
    /**
     * 批量获取汇率
     */
    @Operation(summary = "批量获取汇率", description = "获取一个基础货币对多个目标货币的汇率")
    @GetMapping("/rates")
    public Result<Map<String, Object>> getRates(
            @Parameter(description = "基础货币", example = "USD") @RequestParam String base,
            @Parameter(description = "目标货币列表（逗号分隔）", example = "CNY,EUR,JPY") @RequestParam String targets
    ) {
        String[] targetArray = targets.split(",");
        Map<String, BigDecimal> rates = fiatExchangeRateProvider.getRates(base, targetArray);
        
        Map<String, Object> result = new HashMap<>();
        result.put("baseCurrency", base.toUpperCase());
        result.put("rates", rates);
        result.put("count", rates.size());
        
        return Result.success(result);
    }
    
    /**
     * 获取支持的法币列表
     */
    @Operation(summary = "获取支持的法币列表", description = "获取系统支持的所有法币")
    @GetMapping("/supported")
    public Result<Map<String, String>> getSupportedCurrencies() {
        Map<String, String> currencies = fiatExchangeRateProvider.getSupportedCurrencies();
        return Result.success(currencies);
    }
    
    /**
     * 清除汇率缓存
     */
    @Operation(summary = "清除汇率缓存", description = "清除所有法币汇率缓存数据")
    @PostMapping("/cache/clear")
    public Result<String> clearCache() {
        fiatExchangeRateProvider.clearCache();
        return Result.success("法币汇率缓存已清除");
    }
    
    /**
     * 检查服务状态
     */
    @Operation(summary = "检查服务状态", description = "检查法币汇率服务是否可用")
    @GetMapping("/health")
    public Result<Map<String, Object>> checkHealth() {
        boolean available = fiatExchangeRateProvider.isAvailable();
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", available ? "UP" : "DOWN");
        result.put("service", "CurrencyAPI");
        result.put("available", available);
        
        return Result.success(result);
    }
}

