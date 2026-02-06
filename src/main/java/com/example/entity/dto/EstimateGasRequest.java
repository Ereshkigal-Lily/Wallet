package com.example.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "估算Gas请求")
public class EstimateGasRequest {
    @Schema(description = "链类型", example = "ETH")
    private String chainType;
    
    @Schema(description = "发送地址", example = "0x1234567890abcdef1234567890abcdef12345678")
    private String fromAddress;
    
    @Schema(description = "目标地址", example = "0x876543210fedcba09876543210fedcba09876543")
    private String toAddress;
    
    @Schema(description = "交易金额", example = "0.1")
    private String amount;
    
    @Schema(description = "Token合约地址（可选，原生代币转账则为空）", example = "0xdAC17F958D2ee523a2206206994597C13D831ec7")
    private String tokenContractAddress;
}