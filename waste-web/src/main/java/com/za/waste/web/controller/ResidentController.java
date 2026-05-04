package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.common.util.SecurityUtils;
import com.za.waste.entity.DisposalRecord;
import com.za.waste.entity.PointsRecord;
import com.za.waste.entity.RewardRedemption;
import com.za.waste.entity.dto.ResidentProfileVO;
import com.za.waste.service.DisposalService;
import com.za.waste.service.PointsService;
import com.za.waste.service.ResidentService;
import com.za.waste.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "居民接口")
@RestController
@RequestMapping("/api/residents")
@RequiredArgsConstructor
public class ResidentController {
    
    private final ResidentService residentService;
    private final DisposalService disposalService;
    private final RewardService rewardService;
    private final PointsService pointsService;
    
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/profile")
    public Result<ResidentProfileVO> getProfile() {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(residentService.getProfile(userId));
    }
    
    @Operation(summary = "获取今日获得积分")
    @GetMapping("/points/today")
    public Result<Integer> getTodayPoints() {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(pointsService.getTodayEarnedPoints(userId));
    }
    
    @Operation(summary = "获取即将过期积分")
    @GetMapping("/points/expiring")
    public Result<Integer> getExpiringPoints() {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(pointsService.getExpiringPoints(userId));
    }
    
    @Operation(summary = "获取我的投放记录")
    @GetMapping("/disposals")
    public Result<List<DisposalRecord>> getMyDisposals(
            @RequestParam(defaultValue = "20") int limit) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(disposalService.getMyRecords(userId, limit));
    }
    
    @Operation(summary = "获取我的兑换记录")
    @GetMapping("/redemptions")
    public Result<List<RewardRedemption>> getMyRedemptions(
            @RequestParam(defaultValue = "20") int limit) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(rewardService.getMyRedemptions(userId, limit));
    }
}
