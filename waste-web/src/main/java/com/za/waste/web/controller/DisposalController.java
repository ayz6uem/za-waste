package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.common.util.SecurityUtils;
import com.za.waste.entity.DisposalRecord;
import com.za.waste.entity.Supervisor;
import com.za.waste.entity.dto.DisposalRecordDTO;
import com.za.waste.service.DisposalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "投放记录接口")
@RestController
@RequestMapping("/api/disposal")
@RequiredArgsConstructor
public class DisposalController {
    
    private final DisposalService disposalService;
    
    @Operation(summary = "记录投放（督导员操作）")
    @PostMapping("/record")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    public Result<DisposalRecord> recordDisposal(@Valid @RequestBody DisposalRecordDTO dto) {
        Long supervisorId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        
        String supervisorName = "督导员";
        
        DisposalRecord record = disposalService.recordDisposal(dto, supervisorId, supervisorName);
        return Result.success(record);
    }
    
    @Operation(summary = "居民自助投放记录（智能垃圾箱）")
    @PostMapping("/record/self")
    @PreAuthorize("hasRole('RESIDENT')")
    public Result<DisposalRecord> recordSelfDisposal(@Valid @RequestBody DisposalRecordDTO dto) {
        Long residentId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        dto.setResidentId(residentId);
        
        DisposalRecord record = disposalService.recordSelfDisposal(dto);
        return Result.success(record);
    }
    
    @Operation(summary = "获取督导员今日投放记录")
    @GetMapping("/records/today")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public Result<List<DisposalRecord>> getTodayRecords() {
        Long supervisorId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));
        return Result.success(disposalService.getTodayRecordsBySupervisor(supervisorId));
    }
}
