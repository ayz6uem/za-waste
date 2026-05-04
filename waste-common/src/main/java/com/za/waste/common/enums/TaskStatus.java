package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "任务状态")
public enum TaskStatus {
    
    @Schema(description = "计划中")
    PLANNED("计划中"),
    
    @Schema(description = "进行中")
    IN_PROGRESS("进行中"),
    
    @Schema(description = "已完成")
    COMPLETED("已完成");
    
    private final String description;
    
    TaskStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
