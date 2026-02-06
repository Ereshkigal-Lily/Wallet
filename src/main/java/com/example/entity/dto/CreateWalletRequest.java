package com.example.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "创建钱包请求")
public class CreateWalletRequest {
    @Schema(description = "钱包名称", example = "My Wallet")
    private String walletName;
    
    @Schema(description = "钱包地址", example = "0x1234567890123456789012345678901234567890")
    private String address;
    
    @Schema(description = "链类型", example = "ETH")
    private String chainType;
    
    @Schema(description = "钱包类型", example = "mnemonic")
    private String walletType;
}
