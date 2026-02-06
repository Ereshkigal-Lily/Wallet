package com.example.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "添加Token请求")
public class AddTokenRequest {
    @Schema(description = "钱包ID", example = "1")
    private Long walletId;
    
    @Schema(description = "Token合约地址", example = "0xdAC17F958D2ee523a2206206994597C13D831ec7")
    private String tokenContractAddress;
    
    @Schema(description = "Token符号", example = "USDT")
    private String tokenSymbol;
    
    @Schema(description = "Token小数位数", example = "6")
    private int decimals;
}