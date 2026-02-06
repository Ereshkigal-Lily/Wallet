package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.entity.dto.TokenViewWebhookNotification;
import com.example.entity.po.DepositRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tokenview 地址监控服务
 * 提供地址监控、Webhook管理等功能
 */
@Slf4j
@Service
public class TokenViewMonitorService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Autowired
    private DepositService depositService;

    @Autowired
    private WalletAddressService walletAddressService;

    @Value("${third-party.tokenview.api-url}")
    private String apiUrl;

    @Value("${third-party.tokenview.monitor.api-key}")
    private String monitorApiKey;

    @Value("${third-party.tokenview.monitor.webhook-secret}")
    private String webhookSecret;

    @Value("${third-party.tokenview.tx-monitor.api-key:}")
    private String txMonitorApiKey;

    @Value("${third-party.tokenview.tx-monitor.webhook-secret:}")
    private String txMonitorWebhookSecret;

    @Value("${third-party.tokenview.timeout:10}")
    private int timeout;

    /**
     * 支持的链类型映射
     */
    private static final Map<String, String> CHAIN_TYPE_MAP = new HashMap<>();

    static {
        CHAIN_TYPE_MAP.put("BTC", "btc");
        CHAIN_TYPE_MAP.put("ETH", "eth");
        CHAIN_TYPE_MAP.put("TRX", "trx");
        CHAIN_TYPE_MAP.put("LTC", "ltc");
        CHAIN_TYPE_MAP.put("BCH", "bch");
        CHAIN_TYPE_MAP.put("DOGE", "doge");
        CHAIN_TYPE_MAP.put("ETC", "etc");
        CHAIN_TYPE_MAP.put("DASH", "dash");
        CHAIN_TYPE_MAP.put("USDT", "usdt");
        CHAIN_TYPE_MAP.put("RVN", "rvn");
        CHAIN_TYPE_MAP.put("BSC", "bsc");
        CHAIN_TYPE_MAP.put("ARB", "arb");
        CHAIN_TYPE_MAP.put("Arbitrum", "arb");
    }

    public TokenViewMonitorService(
            WebClient.Builder webClientBuilder,
            ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * 设置 Webhook URL
     * 
     * @param webhookUrl Webhook 接收地址（必须是公网可访问的地址）
     * @return 是否设置成功
     */
    public boolean setWebhookUrl(String webhookUrl) {
        try {
            String url = String.format("%s/monitor/setwebhookurl?apikey=%s", apiUrl, monitorApiKey);

            log.info("设置 Webhook URL: {}", webhookUrl);

            String response = webClient.post()
                    .uri(url)
                    .header("Content-Type", "text/plain")
                    .bodyValue(webhookUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                log.info("Webhook URL 设置成功: {}", webhookUrl);
                return true;
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("设置 Webhook URL 失败: {}", msg);
                return false;
            }

        } catch (Exception e) {
            log.error("设置 Webhook URL 失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "设置 Webhook URL 失败: " + e.getMessage());
        }
    }

    /**
     * 查询当前的 Webhook URL
     * 
     * @return Webhook URL
     */
    public String getWebhookUrl() {
        try {
            String url = String.format("%s/monitor/getwebhookurl?apikey=%s", apiUrl, monitorApiKey);

            log.debug("查询 Webhook URL");

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                JsonNode dataNode = rootNode.get("data");
                if (dataNode != null && !dataNode.isNull()) {
                    return dataNode.asText();
                }
                return null;
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("查询 Webhook URL 失败: {}", msg);
                return null;
            }

        } catch (Exception e) {
            log.error("查询 Webhook URL 失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "查询 Webhook URL 失败: " + e.getMessage());
        }
    }

    /**
     * 添加监控地址
     * 
     * @param chainType 链类型（ETH, BTC, TRX等）
     * @param address 钱包地址（ETH地址需全小写）
     * @return 是否添加成功
     */
    public boolean addMonitorAddress(String chainType, String address) {
        try {
            // 获取链符号（小写）
            String chainSymbol = getChainSymbol(chainType);

            // ETH 地址需要转为小写
            if ("eth".equals(chainSymbol) || "bsc".equals(chainSymbol) || "arb".equals(chainSymbol)) {
                address = address.toLowerCase();
            }

            String url = String.format("%s/monitor/address/add/%s/%s?apikey=%s",
                    apiUrl, chainSymbol, address, monitorApiKey);

            log.info("添加监控地址: chain={}, address={}", chainType, address);

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                log.info("监控地址添加成功: chain={}, address={}", chainType, address);
                return true;
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("添加监控地址失败: {}", msg);
                return false;
            }

        } catch (Exception e) {
            log.error("添加监控地址失败: chain={}, address={}, error={}", chainType, address, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "添加监控地址失败: " + e.getMessage());
        }
    }

    /**
     * 删除监控地址
     * 
     * @param chainType 链类型
     * @param address 钱包地址
     * @return 是否删除成功
     */
    public boolean removeMonitorAddress(String chainType, String address) {
        try {
            String chainSymbol = getChainSymbol(chainType);

            // ETH 地址需要转为小写
            if ("eth".equals(chainSymbol) || "bsc".equals(chainSymbol) || "arb".equals(chainSymbol)) {
                address = address.toLowerCase();
            }

            String url = String.format("%s/monitor/address/remove/%s/%s?apikey=%s",
                    apiUrl, chainSymbol, address, monitorApiKey);

            log.info("删除监控地址: chain={}, address={}", chainType, address);

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                log.info("监控地址删除成功: chain={}, address={}", chainType, address);
                return true;
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("删除监控地址失败: {}", msg);
                return false;
            }

        } catch (Exception e) {
            log.error("删除监控地址失败: chain={}, address={}, error={}", chainType, address, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "删除监控地址失败: " + e.getMessage());
        }
    }

    /**
     * 查询监控地址列表
     * 
     * @param chainType 链类型
     * @param page 页码（从0开始）
     * @return 监控地址列表和分页信息
     */
    public Map<String, Object> getMonitorAddressList(String chainType, int page) {
        try {
            String chainSymbol = getChainSymbol(chainType);

            String url = String.format("%s/monitor/address/list/%s?page=%d&apikey=%s",
                    apiUrl, chainSymbol, page, monitorApiKey);

            log.debug("查询监控地址列表: chain={}, page={}", chainType, page);

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                JsonNode dataNode = rootNode.get("data");
                if (dataNode != null) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("page", dataNode.has("page") ? dataNode.get("page").asInt() : page);
                    result.put("size", dataNode.has("size") ? dataNode.get("size").asInt() : 0);
                    result.put("total", dataNode.has("total") ? dataNode.get("total").asInt() : 0);

                    List<String> addressList = new ArrayList<>();
                    if (dataNode.has("list") && dataNode.get("list").isArray()) {
                        dataNode.get("list").forEach(node -> addressList.add(node.asText()));
                    }
                    result.put("list", addressList);

                    return result;
                }
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("查询监控地址列表失败: {}", msg);
            }

            return null;

        } catch (Exception e) {
            log.error("查询监控地址列表失败: chain={}, page={}, error={}", chainType, page, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "查询监控地址列表失败: " + e.getMessage());
        }
    }

    /**
     * 查询 Webhook 调用历史
     * 
     * @param chainType 链类型
     * @param page 页码（从1开始）
     * @return Webhook 调用历史
     */
    public Map<String, Object> getWebhookHistory(String chainType, int page) {
        try {
            String chainSymbol = getChainSymbol(chainType);

            String url = String.format("%s/monitor/webhookhistory/%s?page=%d&apikey=%s",
                    apiUrl, chainSymbol, page, monitorApiKey);

            log.debug("查询 Webhook 调用历史: chain={}, page={}", chainType, page);

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                JsonNode dataNode = rootNode.get("data");
                if (dataNode != null) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("page", dataNode.has("page") ? dataNode.get("page").asInt() : page);
                    result.put("size", dataNode.has("size") ? dataNode.get("size").asInt() : 0);
                    result.put("total", dataNode.has("total") ? dataNode.get("total").asInt() : 0);

                    List<Map<String, Object>> historyList = new ArrayList<>();
                    if (dataNode.has("list") && dataNode.get("list").isArray()) {
                        dataNode.get("list").forEach(node -> {
                            Map<String, Object> item = new HashMap<>();
                            item.put("coin", node.has("coin") ? node.get("coin").asText() : null);
                            item.put("url", node.has("url") ? node.get("url").asText() : null);
                            item.put("txid", node.has("txid") ? node.get("txid").asText() : null);
                            item.put("response", node.has("response") ? node.get("response").asText() : null);
                            item.put("request", node.has("request") ? node.get("request").asText() : null);
                            item.put("time", node.has("time") ? node.get("time").asLong() : null);
                            item.put("address", node.has("address") ? node.get("address").asText() : null);
                            item.put("confirmations", node.has("confirmations") ? node.get("confirmations").asInt() : null);
                            item.put("tryTimes", node.has("tryTimes") ? node.get("tryTimes").asInt() : null);
                            item.put("height", node.has("height") ? node.get("height").asLong() : null);
                            item.put("statusCode", node.has("statusCode") ? node.get("statusCode").asInt() : null);
                            historyList.add(item);
                        });
                    }
                    result.put("list", historyList);

                    return result;
                }
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("查询 Webhook 调用历史失败: {}", msg);
            }

            return null;

        } catch (Exception e) {
            log.error("查询 Webhook 调用历史失败: chain={}, page={}, error={}", chainType, page, e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "查询 Webhook 调用历史失败: " + e.getMessage());
        }
    }

    /**
     * 验证 Webhook 签名
     * 使用 HMAC SHA-256 算法验证签名是否来自 Tokenview
     * 
     * @param signature 请求头中的签名（X-Tokenview-Signature）
     * @param requestBody 请求体内容
     * @return 签名是否有效
     */
    public boolean verifyWebhookSignature(String signature, String requestBody) {
        try {
            // 使用签名密钥和请求正文生成 HMAC SHA-256 哈希
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmacSha256.init(secretKey);

            byte[] hash = hmacSha256.doFinal(requestBody.getBytes(StandardCharsets.UTF_8));

            // 将哈希值转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String calculatedSignature = hexString.toString();

            // 比较签名
            boolean isValid = calculatedSignature.equals(signature);

            if (!isValid) {
                log.warn("Webhook 签名验证失败: expected={}, actual={}", calculatedSignature, signature);
            }

            return isValid;

        } catch (Exception e) {
            log.error("验证 Webhook 签名失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理 Webhook 通知（地址余额变化）
     * 集成充值服务：自动创建充值记录
     * 使用异步处理，避免阻塞 Webhook 响应
     * 
     * @param notification Webhook 通知内容
     */
    @Async
    public void handleWebhookNotification(TokenViewWebhookNotification notification) {
        try {
            log.info("收到 Webhook 通知: address={}, txid={}, coin={}, value={}, tokenSymbol={}, tokenValue={}",
                    notification.getAddress(),
                    notification.getTxid(),
                    notification.getCoin(),
                    notification.getValue(),
                    notification.getTokenSymbol(),
                    notification.getTokenValue());

            // 1. 检查地址是否在监听列表中
            boolean isWatching = walletAddressService.isWatching(
                    notification.getAddress().toLowerCase(), 
                    notification.getCoin()
            );
            
            if (!isWatching) {
                log.debug("地址未在监听列表中，跳过处理: address={}", notification.getAddress());
                return;
            }

            // 2. 只处理收款交易（余额增加）
            if (!notification.isIncoming()) {
                log.debug("非收款交易，跳过: address={}, value={}", 
                        notification.getAddress(), notification.getValue());
                return;
            }

            log.info("检测到收款交易: address={}, amount={}, token={}",
                    notification.getAddress(),
                    notification.getAbsoluteValue(),
                    notification.isTokenTransaction() ? notification.getTokenSymbol() : notification.getCoin());

            // 3. 创建充值记录
            DepositRecord depositRecord = buildDepositRecordFromNotification(notification);
            
            // 4. 保存充值记录（DepositService 会自动检查重复）
            boolean saved = depositService.saveDepositRecord(depositRecord);
            
            if (saved) {
                log.info("充值记录已创建: address={}, amount={}, txHash={}", 
                        notification.getAddress(),
                        depositRecord.getAmount(),
                        notification.getTxid());
            }

            // 5. 更新确认数（如果确认数增加）
            if (notification.getConfirmations() != null && notification.getConfirmations() > 0) {
                String status = notification.getConfirmations() >= 12 ? "CONFIRMED" : "PENDING";
                depositService.updateConfirmations(
                        notification.getTxid(), 
                        notification.getConfirmations(), 
                        status
                );
            }

        } catch (Exception e) {
            log.error("处理 Webhook 通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 从 Webhook 通知构建充值记录
     */
    private DepositRecord buildDepositRecordFromNotification(TokenViewWebhookNotification notification) {
        DepositRecord depositRecord = new DepositRecord();
        
        // 基本信息
        depositRecord.setAddress(notification.getAddress().toLowerCase());
        depositRecord.setChainType(notification.getCoin());
        depositRecord.setTxHash(notification.getTxid());
        depositRecord.setFromAddress(null); // Tokenview 不提供 from 地址
        depositRecord.setAmount(notification.getAbsoluteValue().toString());
        depositRecord.setBlockNumber(notification.getHeight());
        
        // 时间戳转换（Tokenview 返回的是秒级时间戳）
        if (notification.getTime() != null) {
            depositRecord.setBlockTimestamp(new Date(notification.getTime() * 1000));
        }
        
        // 确认数和状态
        depositRecord.setConfirmations(notification.getConfirmations());
        depositRecord.setStatus(
                notification.getConfirmations() != null && notification.getConfirmations() >= 12 
                        ? "CONFIRMED" 
                        : "PENDING"
        );
        depositRecord.setIsNotified(0);
        
        // Token 信息
        if (notification.isTokenTransaction()) {
            depositRecord.setTokenContractAddress(notification.getTokenAddress());
            depositRecord.setTokenSymbol(notification.getTokenSymbol());
        } else {
            // 原生币
            depositRecord.setTokenSymbol(notification.getCoin());
            depositRecord.setTokenContractAddress(null);
        }
        
        return depositRecord;
    }

    /**
     * 获取链符号（小写）
     */
    private String getChainSymbol(String chainType) {
        String symbol = CHAIN_TYPE_MAP.get(chainType);
        if (symbol == null) {
            throw new BusinessException(ResponseCodeEnum.PARAM_ERROR,
                    "不支持的链类型: " + chainType);
        }
        return symbol;
    }

    /**
     * 获取支持的链类型列表
     */
    public List<String> getSupportedChains() {
        return new ArrayList<>(CHAIN_TYPE_MAP.keySet());
    }

    // ==================== 交易监控相关方法 ====================

    /**
     * 设置交易监控 Webhook URL
     * 
     * @param webhookUrl Webhook 接收地址（必须是公网可访问的地址）
     * @return 是否设置成功
     */
    public boolean setTxMonitorWebhookUrl(String webhookUrl) {
        try {
            String url = String.format("%s/txmonitor/setwebhookurl?apikey=%s", apiUrl, txMonitorApiKey);

            log.info("设置交易监控 Webhook URL: {}", webhookUrl);

            String response = webClient.post()
                    .uri(url)
                    .header("Content-Type", "text/plain")
                    .bodyValue(webhookUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeout))
                    .block();

            JsonNode rootNode = objectMapper.readTree(response);
            int code = rootNode.get("code").asInt();

            if (code == 1) {
                log.info("交易监控 Webhook URL 设置成功: {}", webhookUrl);
                return true;
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "未知错误";
                log.error("设置交易监控 Webhook URL 失败: {}", msg);
                return false;
            }

        } catch (Exception e) {
            log.error("设置交易监控 Webhook URL 失败: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCodeEnum.SYSTEM_ERROR,
                    "设置交易监控 Webhook URL 失败: " + e.getMessage());
        }
    }

    /**
     * 验证交易监控 Webhook 签名
     * 
     * @param signature 请求头中的签名（X-Tokenview-Signature）
     * @param requestBody 请求体内容
     * @return 签名是否有效
     */
    public boolean verifyTxMonitorWebhookSignature(String signature, String requestBody) {
        try {
            // 使用交易监控的签名密钥和请求正文生成 HMAC SHA-256 哈希
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    txMonitorWebhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmacSha256.init(secretKey);

            byte[] hash = hmacSha256.doFinal(requestBody.getBytes(StandardCharsets.UTF_8));

            // 将哈希值转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String calculatedSignature = hexString.toString();

            // 比较签名
            boolean isValid = calculatedSignature.equals(signature);

            if (!isValid) {
                log.warn("交易监控 Webhook 签名验证失败: expected={}, actual={}", calculatedSignature, signature);
            }

            return isValid;

        } catch (Exception e) {
            log.error("验证交易监控 Webhook 签名失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理交易监控通知
     * 根据 txChangeType 判断消息类型并分发处理
     * 
     * @param notificationJson 通知 JSON 字符串
     */
    public void handleTxMonitorNotification(String notificationJson) {
        try {
            JsonNode rootNode = objectMapper.readTree(notificationJson);
            String txChangeType = rootNode.has("txChangeType") ? rootNode.get("txChangeType").asText() : null;

            if (txChangeType == null) {
                log.warn("交易监控通知缺少 txChangeType 字段");
                return;
            }

            log.info("收到交易监控通知: txChangeType={}, txid={}", 
                    txChangeType, 
                    rootNode.has("txid") ? rootNode.get("txid").asText() : "unknown");

            // 根据消息类型分发处理
            switch (txChangeType) {
                case "tokencreate":
                    handleTokenCreateNotification(notificationJson);
                    break;
                case "tokentransfervolume":
                    handleTokenTransferVolumeNotification(notificationJson);
                    break;
                case "event":
                    handleWeb3EventNotification(notificationJson);
                    break;
                default:
                    log.warn("未知的交易监控消息类型: {}", txChangeType);
            }

        } catch (Exception e) {
            log.error("处理交易监控通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理代币上链通知
     */
    private void handleTokenCreateNotification(String notificationJson) {
        try {
            com.example.entity.dto.TokenCreateNotification notification = 
                    objectMapper.readValue(notificationJson, com.example.entity.dto.TokenCreateNotification.class);

            log.info("代币上链通知: tokenSymbol={}, tokenName={}, tokenAddress={}, creator={}, txid={}",
                    notification.getTokenSymbol(),
                    notification.getTokenName(),
                    notification.getTokenAddress(),
                    notification.getCreator(),
                    notification.getTxid());

            // TODO: 在此添加业务逻辑
            // 1. 保存新代币信息到数据库
            // 2. 通知管理员
            // 3. 更新代币列表

        } catch (Exception e) {
            log.error("处理代币上链通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理代币交易大额异动通知
     */
    private void handleTokenTransferVolumeNotification(String notificationJson) {
        try {
            com.example.entity.dto.TokenTransferVolumeNotification notification = 
                    objectMapper.readValue(notificationJson, com.example.entity.dto.TokenTransferVolumeNotification.class);

            BigDecimal transferAmount = notification.getTransferAmount();

            log.info("代币交易大额异动通知: tokenSymbol={}, from={}, to={}, amount={}, txid={}",
                    notification.getTokenSymbol(),
                    notification.getFromAddr(),
                    notification.getToAddr(),
                    transferAmount,
                    notification.getTxid());

            // TODO: 在此添加业务逻辑
            // 1. 记录大额交易
            // 2. 触发风控检查
            // 3. 发送告警通知

        } catch (Exception e) {
            log.error("处理代币交易大额异动通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理 Web3 Event 通知
     */
    private void handleWeb3EventNotification(String notificationJson) {
        try {
            com.example.entity.dto.Web3EventNotification notification = 
                    objectMapper.readValue(notificationJson, com.example.entity.dto.Web3EventNotification.class);

            log.info("Web3 Event 通知: address={}, topic={}, txid={}",
                    notification.getAddress(),
                    notification.getTopic(),
                    notification.getTxid());

            // TODO: 在此添加业务逻辑
            // 1. 解析 Event 数据
            // 2. 根据 topic 处理不同的事件类型
            // 3. 更新相关状态

        } catch (Exception e) {
            log.error("处理 Web3 Event 通知失败: {}", e.getMessage(), e);
        }
    }
}

