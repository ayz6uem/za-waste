package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.common.util.SecurityUtils;
import com.za.waste.entity.RewardItem;
import com.za.waste.entity.RewardRedemption;
import com.za.waste.entity.dto.RewardRedeemDTO;
import com.za.waste.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "积分商城接口")
@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardController {
    
    private final RewardService rewardService;
    
    @Operation(summary = "获取可兑换商品列表")
    @GetMapping
    public Result<List<RewardItem>> getRewards() {
        return Result.success(rewardService.getAvailableRewards());
    }
    
    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<RewardItem> getRewardDetail(@PathVariable Long id) {
        RewardItem item = rewardService.getRewardById(id);
        if (item == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(item);
    }
    
    @Operation(summary = "兑换商品")
    @PostMapping("/{id}/redeem")
    public Result<RewardRedemption> redeem(
            @PathVariable Long id,
            @Valid @RequestBody RewardRedeemDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        
        dto.setRewardItemId(id);
        RewardRedemption redemption = rewardService.redeem(userId, dto);
        return Result.success(redemption);
    }
    
    @Operation(summary = "取消兑换")
    @PostMapping("/redemptions/{id}/cancel")
    public Result<Void> cancelRedemption(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        
        rewardService.cancelRedemption(id, userId);
        return Result.success();
    }
    
    @Operation(summary = "获取我的兑换记录")
    @GetMapping("/redemptions/mine")
    public Result<List<RewardRedemption>> getMyRedemptions(
            @RequestParam(defaultValue = "20") int limit) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(rewardService.getMyRedemptions(userId, limit));
    }
}
