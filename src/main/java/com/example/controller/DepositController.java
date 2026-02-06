package com.example.controller;

import com.example.common.Result;
import com.example.entity.po.DepositRecord;
import com.example.service.DepositService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 充值记录 Controller
 */
@Tag(name = "充值记录", description = "充值历史和通知相关接口")
@RestController
@RequestMapping("/api/deposit")
public class DepositController {
    
    @Autowired
    private DepositService depositService;
    
    @Operation(summary = "获取充值历史", description = "查询地址的充值记录")
    @GetMapping("/history")
    public Result<List<DepositRecord>> getDepositHistory(
            @RequestParam String address,
            @RequestParam String chainType
    ) {
        List<DepositRecord> deposits = depositService.getDepositHistory(address, chainType);
        return Result.success(deposits);
    }
    
    @Operation(summary = "获取待确认充值", description = "查询待确认的充值记录")
    @GetMapping("/pending")
    public Result<List<DepositRecord>> getPendingDeposits(
            @RequestParam String chainType
    ) {
        List<DepositRecord> deposits = depositService.getPendingDeposits(chainType);
        return Result.success(deposits);
    }
}

