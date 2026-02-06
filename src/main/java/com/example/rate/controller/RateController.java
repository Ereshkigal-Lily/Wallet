package com.example.rate.controller;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.common.Result;
import com.example.entity.dto.ConvertCurrencyRequest;
import com.example.rate.model.RateResult;
import com.example.rate.provider.CoinGeckoRateProvider;
import com.example.rate.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 汇率控制器
 * 提供汇率查询、币种转换等接口（去中心化模式，无需登录）
 */
@Tag(name = "汇率管理", description = "汇率查询和币种转换相关接口")
@RestController
@RequestMapping("/api/rate")
public class RateController {

    @Autowired
    private ExchangeRateService exchangeRateService;

    /**
     * 获取汇率
     */
    @Operation(summary = "获取汇率", description = "获取指定币种对的实时汇率")
    @GetMapping("/get")
    public Result<RateResult> getRate(
            @RequestParam String fromSymbol,
            @RequestParam String toSymbol) {
        RateResult rate = exchangeRateService.getRate(fromSymbol, toSymbol);
        return Result.success(rate);
    }

    /**
     * 批量获取汇率
     */
    @Operation(summary = "批量获取汇率", description = "批量获取指定源币种到多个目标币种的汇率")
    @PostMapping("/batch")
    public Result<Map<String, RateResult>> getRates(
            @RequestParam String fromSymbol,
            @RequestBody List<String> toSymbols) {
        Map<String, RateResult> rates = exchangeRateService.getRates(fromSymbol, toSymbols);
        return Result.success(rates);
    }

    /**
     * 币种转换
     */
    @Operation(summary = "币种转换", description = "将指定金额从源币种转换为目标币种")
    @PostMapping("/convert")
    public Result<Map<String, Object>> convert(@RequestBody ConvertCurrencyRequest request) {
        if (request.getFromSymbol() == null || request.getToSymbol() == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "币种符号不能为空");
        }
        if (request.getAmount() == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR, "金额不能为空");
        }

        // 获取汇率
        RateResult rateResult = exchangeRateService.getRate(
                request.getFromSymbol(), request.getToSymbol());

        // 转换金额
        BigDecimal convertedAmount = exchangeRateService.convert(
                request.getFromSymbol(),
                request.getToSymbol(),
                request.getAmount());

        // 构建响应
        Map<String, Object> result = new HashMap<>();
        result.put("fromSymbol", request.getFromSymbol().toUpperCase());
        result.put("toSymbol", request.getToSymbol().toUpperCase());
        result.put("amount", request.getAmount());
        result.put("convertedAmount", convertedAmount);
        result.put("rate", rateResult.getRate());
        result.put("provider", rateResult.getProvider());
        result.put("timestamp", rateResult.getTimestamp());

        return Result.success(result);
    }

    /**
     * 计算资产总估值
     */
    @Operation(summary = "计算资产总估值", description = "计算多个币种资产的总估值（按指定法币）")
    @PostMapping("/total-value")
    public Result<Map<String, Object>> getTotalValue(
            @RequestBody Map<String, BigDecimal> assets,
            @RequestParam String targetCurrency) {

        BigDecimal totalValue = exchangeRateService.getTotalValue(assets, targetCurrency);

        Map<String, Object> result = new HashMap<>();
        result.put("targetCurrency", targetCurrency.toUpperCase());
        result.put("totalValue", totalValue);
        result.put("assetCount", assets.size());

        return Result.success(result);
    }

    /**
     * 获取支持的币种列表
     */
    @Operation(summary = "获取支持的币种列表", description = "获取系统支持的所有加密货币列表")
    @GetMapping("/supported-currencies")
    public Result<Map<String, Object>> getSupportedCurrencies() {
        Map<String, Object> result = new HashMap<>();
        result.put("cryptocurrencies", CoinGeckoRateProvider.getSupportedCurrencies());
        result.put("fiatCurrencies", CoinGeckoRateProvider.getSupportedFiatCurrencies());
        result.put("provider", exchangeRateService.getProviderName());
        return Result.success(result);
    }

    /**
     * 清除汇率缓存
     */
    @Operation(summary = "清除汇率缓存", description = "清除所有汇率缓存数据")
    @PostMapping("/cache/clear")
    public Result<String> clearCache() {
        exchangeRateService.clearCache();
        return Result.success("缓存已清除");
    }

    /**
     * 清除指定币种对的缓存
     */
    @Operation(summary = "清除指定缓存", description = "清除指定币种对的汇率缓存")
    @DeleteMapping("/cache")
    public Result<String> clearCache(
            @RequestParam String fromSymbol,
            @RequestParam String toSymbol) {
        exchangeRateService.clearCache(fromSymbol, toSymbol);
        return Result.success("缓存已清除");
    }

    /**
     * 检查汇率提供商状态
     */
    @Operation(summary = "检查提供商状态", description = "检查汇率提供商是否可用")
    @GetMapping("/provider/status")
    public Result<Map<String, Object>> getProviderStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("provider", exchangeRateService.getProviderName());
        status.put("available", exchangeRateService.isProviderAvailable());
        return Result.success(status);
    }

    /**
     * 获取常用币种的实时价格（USD）
     */
    @Operation(summary = "获取常用币种价格", description = "获取常用加密货币的美元价格")
    @GetMapping("/prices")
    public Result<Map<String, BigDecimal>> getCommonPrices() {
        List<String> commonSymbols = List.of("BTC", "ETH", "USDT", "BNB", "USDC");
        Map<String, RateResult> rates = exchangeRateService.getRates("USD", commonSymbols);

        Map<String, BigDecimal> prices = new HashMap<>();
        for (Map.Entry<String, RateResult> entry : rates.entrySet()) {
            // 注意：这里获取的是 USD -> Crypto 的汇率，需要取倒数得到价格
            BigDecimal rate = entry.getValue().getRate();
            if (rate.compareTo(BigDecimal.ZERO) > 0) {
                prices.put(entry.getKey(), BigDecimal.ONE.divide(rate, 8, java.math.RoundingMode.HALF_UP));
            }
        }

        return Result.success(prices);
    }

    /**
     * 获取市场行情摘要
     */
    @Operation(summary = "获取市场行情", description = "获取主要币种的市场行情摘要")
    @GetMapping("/market-summary")
    public Result<Map<String, Object>> getMarketSummary() {
        List<String> mainSymbols = List.of("BTC", "ETH", "BNB", "USDT");
        List<String> fiatSymbols = List.of("USD", "CNY", "EUR");

        Map<String, Object> summary = new HashMap<>();

        for (String crypto : mainSymbols) {
            Map<String, RateResult> rates = exchangeRateService.getRates(crypto, fiatSymbols);
            Map<String, BigDecimal> priceMap = new HashMap<>();
            for (Map.Entry<String, RateResult> entry : rates.entrySet()) {
                priceMap.put(entry.getKey(), entry.getValue().getRate());
            }
            summary.put(crypto, priceMap);
        }

        return Result.success(summary);
    }
}

