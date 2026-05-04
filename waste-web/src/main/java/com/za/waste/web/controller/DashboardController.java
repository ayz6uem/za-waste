package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.entity.dto.DashboardStatsVO;
import com.za.waste.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据大屏接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @Operation(summary = "获取数据大屏统计")
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DashboardStatsVO> getDashboardStats() {
        return Result.success(dashboardService.getDashboardStats());
    }
    
    @Operation(summary = "数据报表导出")
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> exportStats(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success("报表导出功能待实现");
    }
}
