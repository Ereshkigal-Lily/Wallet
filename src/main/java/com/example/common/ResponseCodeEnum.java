package com.example.common;

/**
 * 响应状态码枚举
 * 统一管理所有错误码和消息
 */
public enum ResponseCodeEnum {

    // ==================== 通用状态码 ====================
    SUCCESS(0, "操作成功"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),

    // ==================== 去中心化钱包无需认证相关错误码 ====================
    // 已移除所有认证和用户相关错误码

    // ==================== 钱包相关 ====================
    WALLET_NOT_FOUND(3001, "钱包不存在"),
    WALLET_CREATE_FAILED(3002, "钱包创建失败"),
    WALLET_ADDRESS_INVALID(3003, "钱包地址无效"),
    WALLET_ALREADY_EXISTS(3004, "钱包已存在"),
    WALLET_DELETE_FAILED(3005, "钱包删除失败"),
    WALLET_UPDATE_FAILED(3006, "钱包更新失败"),

    // ==================== 资产相关 ====================
    ASSET_NOT_FOUND(4001, "资产不存在"),
    ASSET_QUERY_FAILED(4002, "资产查询失败"),
    TOKEN_BALANCE_QUERY_FAILED(4003, "Token余额查询失败"),
    TOKEN_ADD_FAILED(4004, "添加Token失败"),
    TOKEN_HIDE_FAILED(4005, "隐藏Token失败"),
    TOKEN_METADATA_QUERY_FAILED(4006, "Token元数据查询失败"),
    TOKEN_ALREADY_EXISTS(4007, "Token已存在"),

    // ==================== 交易相关 ====================
    TRANSACTION_NOT_FOUND(5001, "交易不存在"),
    TRANSACTION_BUILD_FAILED(5002, "交易构建失败"),
    TRANSACTION_BROADCAST_FAILED(5003, "交易广播失败"),
    TRANSACTION_QUERY_FAILED(5004, "交易查询失败"),
    GAS_ESTIMATE_FAILED(5005, "Gas估算失败"),

    // ==================== 区块链相关 ====================
    CHAIN_NOT_SUPPORTED(6001, "不支持的区块链"),
    CHAIN_RPC_ERROR(6002, "区块链RPC调用失败"),
    CHAIN_CONFIG_ERROR(6003, "区块链配置错误"),
    CHAIN_NOT_FOUND(6004, "区块链配置不存在"),
    CHAIN_TYPE_EMPTY(6005, "链类型不能为空"),
    CHAIN_NAME_EMPTY(6006, "链名称不能为空"),
    CHAIN_RPC_URL_EMPTY(6007, "RPC节点地址不能为空"),
    CHAIN_NATIVE_SYMBOL_EMPTY(6008, "原生币符号不能为空"),
    CHAIN_ALREADY_EXISTS(6009, "链配置已存在"),
    CHAIN_CREATE_FAILED(6010, "链配置创建失败"),
    CHAIN_UPDATE_FAILED(6011, "链配置更新失败"),
    CHAIN_DELETE_FAILED(6012, "链配置删除失败"),

    // ==================== 权限相关 ====================
    PERMISSION_DENIED(7001, "权限不足"),
    ROLE_NOT_FOUND(7002, "角色不存在"),

    // ==================== 加密相关 ====================
    ENCRYPT_FAILED(8001, "加密失败"),
    DECRYPT_FAILED(8002, "解密失败"),

    // ==================== 缓存相关 ====================
    CACHE_ERROR(9001, "缓存操作失败"),
    REDIS_CONNECTION_FAILED(9002, "Redis连接失败"),

    // ==================== 汇率相关 ====================
    RATE_PROVIDER_ERROR(10001, "汇率提供商调用失败"),
    RATE_NOT_FOUND(10002, "汇率不存在"),
    RATE_API_LIMIT(10003, "汇率API请求频率超限"),
    RATE_CONVERSION_FAILED(10004, "汇率转换失败"),
    CURRENCY_NOT_SUPPORTED(10005, "不支持的币种"),
    RATE_CACHE_ERROR(10006, "汇率缓存错误");

    private final Integer code;
    private final String msg;

    ResponseCodeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    /**
     * 根据错误码获取枚举
     */
    public static ResponseCodeEnum getByCode(Integer code) {
        for (ResponseCodeEnum codeEnum : values()) {
            if (codeEnum.getCode().equals(code)) {
                return codeEnum;
            }
        }
        return null;
    }
}

