package com.example.controller;

import com.example.common.ResponseCodeEnum;
import com.example.common.Result;
import com.example.service.TokenViewMonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tokenview 地址监控管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/tokenview/monitor")
@Tag(name = "Tokenview 地址监控", description = "地址监控管理接口，支持实时监控钱包地址余额变化")
public class TokenViewMonitorController {

    @Autowired
    private TokenViewMonitorService monitorService;

    /**
     * 设置 Webhook URL
     */
    @Operation(summary = "设置 Webhook URL", 
               description = "设置接收余额变化通知的 Webhook URL（必须是公网可访问的地址）")
    @PostMapping("/webhook-url")
    public Result<Map<String, Object>> setWebhookUrl(@RequestBody Map<String, String> request) {
        String webhookUrl = request.get("webhookUrl");
        
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
            return Result.error(ResponseCodeEnum.PARAM_ERROR.getCode(), "Webhook URL 不能为空");
        }
        
        boolean success = monitorService.setWebhookUrl(webhookUrl);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("webhookUrl", webhookUrl);
        
        return success ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "设置 Webhook URL 失败");
    }

    /**
     * 查询当前的 Webhook URL
     */
    @Operation(summary = "查询 Webhook URL", description = "查询当前配置的 Webhook URL")
    @GetMapping("/webhook-url")
    public Result<Map<String, Object>> getWebhookUrl() {
        String webhookUrl = monitorService.getWebhookUrl();
        
        Map<String, Object> result = new HashMap<>();
        result.put("webhookUrl", webhookUrl);
        
        return Result.success(result);
    }

    /**
     * 添加监控地址
     */
    @Operation(summary = "添加监控地址", 
               description = "添加需要监控的钱包地址（ETH地址会自动转为小写）")
    @PostMapping("/address/add")
    public Result<Map<String, Object>> addMonitorAddress(
            @RequestParam String chainType,
            @RequestParam String address) {
        
        boolean success = monitorService.addMonitorAddress(chainType, address);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("chainType", chainType);
        result.put("address", address);
        
        return success ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "添加监控地址失败");
    }

    /**
     * 删除监控地址
     */
    @Operation(summary = "删除监控地址", description = "删除不再需要监控的地址")
    @DeleteMapping("/address/remove")
    public Result<Map<String, Object>> removeMonitorAddress(
            @RequestParam String chainType,
            @RequestParam String address) {
        
        boolean success = monitorService.removeMonitorAddress(chainType, address);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("chainType", chainType);
        result.put("address", address);
        
        return success ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "删除监控地址失败");
    }

    /**
     * 查询监控地址列表
     */
    @Operation(summary = "查询监控地址列表", description = "分页查询指定链的监控地址列表")
    @GetMapping("/address/list")
    public Result<Map<String, Object>> getMonitorAddressList(
            @RequestParam String chainType,
            @RequestParam(defaultValue = "0") int page) {
        
        Map<String, Object> result = monitorService.getMonitorAddressList(chainType, page);
        
        return result != null ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "查询监控地址列表失败");
    }

    /**
     * 查询 Webhook 调用历史
     */
    @Operation(summary = "查询 Webhook 调用历史", 
               description = "分页查询指定链的 Webhook 调用历史记录（每页100条）")
    @GetMapping("/webhook-history")
    public Result<Map<String, Object>> getWebhookHistory(
            @RequestParam String chainType,
            @RequestParam(defaultValue = "1") int page) {
        
        Map<String, Object> result = monitorService.getWebhookHistory(chainType, page);
        
        return result != null ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "查询 Webhook 调用历史失败");
    }

    /**
     * 批量添加监控地址
     */
    @Operation(summary = "批量添加监控地址", description = "批量添加多个监控地址")
    @PostMapping("/address/batch-add")
    public Result<Map<String, Object>> batchAddMonitorAddresses(
            @RequestParam String chainType,
            @RequestBody List<String> addresses) {
        
        int successCount = 0;
        int failCount = 0;
        
        for (String address : addresses) {
            boolean success = monitorService.addMonitorAddress(chainType, address);
            if (success) {
                successCount++;
            } else {
                failCount++;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", addresses.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("chainType", chainType);
        
        return Result.success(result);
    }

    /**
     * 批量删除监控地址
     */
    @Operation(summary = "批量删除监控地址", description = "批量删除多个监控地址")
    @DeleteMapping("/address/batch-remove")
    public Result<Map<String, Object>> batchRemoveMonitorAddresses(
            @RequestParam String chainType,
            @RequestBody List<String> addresses) {
        
        int successCount = 0;
        int failCount = 0;
        
        for (String address : addresses) {
            boolean success = monitorService.removeMonitorAddress(chainType, address);
            if (success) {
                successCount++;
            } else {
                failCount++;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", addresses.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("chainType", chainType);
        
        return Result.success(result);
    }

    /**
     * 获取支持的链类型列表
     */
    @Operation(summary = "获取支持的链类型", description = "获取支持地址监控的所有链类型")
    @GetMapping("/supported-chains")
    public Result<List<String>> getSupportedChains() {
        List<String> chains = monitorService.getSupportedChains();
        return Result.success(chains);
    }

    // ==================== 交易监控相关接口 ====================

    /**
     * 设置交易监控 Webhook URL
     */
    @Operation(summary = "设置交易监控 Webhook URL", 
               description = "设置接收交易监控通知的 Webhook URL（代币上链、大额异动、Web3 Event）")
    @PostMapping("/tx-monitor/webhook-url")
    public Result<Map<String, Object>> setTxMonitorWebhookUrl(@RequestBody Map<String, String> request) {
        String webhookUrl = request.get("webhookUrl");
        
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
            return Result.error(ResponseCodeEnum.PARAM_ERROR.getCode(), "Webhook URL 不能为空");
        }
        
        boolean success = monitorService.setTxMonitorWebhookUrl(webhookUrl);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("webhookUrl", webhookUrl);
        
        return success ? Result.success(result) : Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "设置交易监控 Webhook URL 失败");
    }
}

