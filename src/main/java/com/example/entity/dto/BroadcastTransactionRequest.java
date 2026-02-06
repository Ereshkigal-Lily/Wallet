package com.example.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "广播交易请求")
public class BroadcastTransactionRequest {
    @Schema(description = "链类型", example = "ETH")
    private String chainType;
    
    @Schema(description = "签名后的交易数据", example = "0xf86a018504a817c80082520894876543210fedcba09876543210fedcba0987654387038d7ea4c680008025a00000000000000000000000000000000000000000000000000000000000000000a00000000000000000000000000000000000000000000000000000000000000000")
    private String signedTransaction;
}