package com.example.controller;

import com.example.entity.dto.TokenViewWebhookNotification;
import com.example.service.TokenViewMonitorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Tokenview Webhook 通知接收接口
 * 接收 Tokenview 推送的地址余额变化通知和交易监控通知
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook")
@Tag(name = "Webhook 通知", description = "接收 Tokenview 推送的地址余额变化通知和交易监控通知")
public class TokenViewWebhookController {

    @Autowired
    private TokenViewMonitorService monitorService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 接收 Tokenview Webhook 通知
     * 当被监控地址的余额发生变化时，Tokenview 会 POST 消息到此接口
     * 
     * 注意事项：
     * 1. 响应码必须是 200
     * 2. 响应 body 必须返回非空文本（如 "ok"）
     * 3. 如发送失败，Tokenview 会自动重试 3 次
     */
    @Operation(summary = "接收 Tokenview Webhook 通知", 
               description = "接收地址余额变化通知，必须返回200和非空文本")
    @PostMapping("/tokenview")
    public ResponseEntity<String> receiveWebhook(
            @RequestHeader(value = "X-Tokenview-Signature", required = false) String signature,
            @RequestBody String requestBody) {
        
        try {
            log.info("收到 Tokenview Webhook 通知，签名: {}", signature);
            log.debug("请求体: {}", requestBody);

            // 1. 验证签名（可选，但强烈推荐）
            if (signature != null && !signature.isEmpty()) {
                boolean isValid = monitorService.verifyWebhookSignature(signature, requestBody);
                if (!isValid) {
                    log.warn("Webhook 签名验证失败，拒绝处理");
                    // 即使签名验证失败，也返回 200，避免 Tokenview 重试
                    return ResponseEntity.ok("signature verification failed");
                }
            } else {
                log.warn("未提供签名，跳过签名验证");
            }

            // 2. 解析 Webhook 通知
            TokenViewWebhookNotification notification = objectMapper.readValue(
                    requestBody, TokenViewWebhookNotification.class);

            // 3. 处理通知
            monitorService.handleWebhookNotification(notification);

            // 4. 返回成功响应（必须是 200 和非空文本）
            log.info("Webhook 通知处理成功: address={}, txid={}", 
                    notification.getAddress(), notification.getTxid());
            
            return ResponseEntity.ok("ok");

        } catch (Exception e) {
            log.error("处理 Webhook 通知失败: {}", e.getMessage(), e);
            
            // 即使处理失败，也返回 200，避免 Tokenview 重试
            // 如果需要重试，可以返回非 200 状态码
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }

    /**
     * Webhook 测试接口（用于测试 Webhook 配置是否正确）
     */
    @Operation(summary = "Webhook 测试接口", description = "测试 Webhook 配置是否正确")
    @GetMapping("/tokenview/test")
    public ResponseEntity<String> testWebhook() {
        log.info("Webhook 测试接口被调用");
        return ResponseEntity.ok("Webhook endpoint is working");
    }

    /**
     * 模拟 Webhook 通知（用于开发测试）
     */
    @Operation(summary = "模拟 Webhook 通知", description = "用于开发测试，模拟 Tokenview 发送通知")
    @PostMapping("/tokenview/simulate")
    public ResponseEntity<String> simulateWebhook(@RequestBody TokenViewWebhookNotification notification) {
        try {
            log.info("收到模拟 Webhook 通知");
            
            monitorService.handleWebhookNotification(notification);
            
            return ResponseEntity.ok("ok");
            
        } catch (Exception e) {
            log.error("处理模拟 Webhook 通知失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }

    // ==================== 交易监控 Webhook 接口 ====================

    /**
     * 接收交易监控 Webhook 通知
     * 接收代币上链、大额异动、Web3 Event 等交易监控通知
     * 
     * 注意事项：
     * 1. 响应码必须是 200
     * 2. 响应 body 必须返回非空文本（如 "ok"）
     * 3. 如发送失败，Tokenview 会自动重试 3 次
     */
    @Operation(summary = "接收交易监控 Webhook 通知", 
               description = "接收代币上链、大额异动、Web3 Event 等交易监控通知，必须返回200和非空文本")
    @PostMapping("/tokenview/tx")
    public ResponseEntity<String> receiveTxMonitorWebhook(
            @RequestHeader(value = "X-Tokenview-Signature", required = false) String signature,
            @RequestBody String requestBody) {
        
        try {
            log.info("收到交易监控 Webhook 通知，签名: {}", signature);
            log.debug("请求体: {}", requestBody);

            // 1. 验证签名（可选，但强烈推荐）
            if (signature != null && !signature.isEmpty()) {
                boolean isValid = monitorService.verifyTxMonitorWebhookSignature(signature, requestBody);
                if (!isValid) {
                    log.warn("交易监控 Webhook 签名验证失败，拒绝处理");
                    // 即使签名验证失败，也返回 200，避免 Tokenview 重试
                    return ResponseEntity.ok("signature verification failed");
                }
            } else {
                log.warn("未提供签名，跳过签名验证");
            }

            // 2. 处理交易监控通知
            monitorService.handleTxMonitorNotification(requestBody);

            // 3. 返回成功响应（必须是 200 和非空文本）
            log.info("交易监控 Webhook 通知处理成功");
            
            return ResponseEntity.ok("ok");

        } catch (Exception e) {
            log.error("处理交易监控 Webhook 通知失败: {}", e.getMessage(), e);
            
            // 即使处理失败，也返回 200，避免 Tokenview 重试
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }

    /**
     * 交易监控 Webhook 测试接口
     */
    @Operation(summary = "交易监控 Webhook 测试接口", description = "测试交易监控 Webhook 配置是否正确")
    @GetMapping("/tokenview/tx/test")
    public ResponseEntity<String> testTxMonitorWebhook() {
        log.info("交易监控 Webhook 测试接口被调用");
        return ResponseEntity.ok("Transaction monitor webhook endpoint is working");
    }
}

