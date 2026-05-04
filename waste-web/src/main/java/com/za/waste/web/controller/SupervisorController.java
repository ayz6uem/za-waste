package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.common.util.SecurityUtils;
import com.za.waste.entity.DisposalRecord;
import com.za.waste.service.DisposalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "督导员接口")
@RestController
@RequestMapping("/api/supervisors")
@RequiredArgsConstructor
public class SupervisorController {
    
    private final DisposalService disposalService;
    
    @Operation(summary = "获取今日排班和任务")
    @GetMapping("/tasks/today")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public Result<String> getTodayTasks() {
        return Result.success("排班任务功能待实现");
    }
    
    @Operation(summary = "获取今日投放记录")
    @GetMapping("/disposals/today")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public Result<List<DisposalRecord>> getTodayDisposals() {
        Long supervisorId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(disposalService.getTodayRecordsBySupervisor(supervisorId));
    }
    
    @Operation(summary = "排班管理")
    @PostMapping("/schedule")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    public Result<String> createSchedule() {
        return Result.success("排班功能待实现");
    }
}
