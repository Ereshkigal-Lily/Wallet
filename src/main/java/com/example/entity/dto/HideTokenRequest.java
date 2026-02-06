package com.example.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "隐藏Token请求")
public class HideTokenRequest {
    @Schema(description = "钱包ID", example = "1")
    private Long walletId;
    
    @Schema(description = "Token ID", example = "1")
    private Long tokenId;
}