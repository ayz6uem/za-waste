package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "时间段")
public enum TimeSlot {
    
    @Schema(description = "上午")
    MORNING("上午", "08:00-12:00"),
    
    @Schema(description = "下午")
    AFTERNOON("下午", "14:00-18:00");
    
    private final String description;
    private final String timeRange;
    
    TimeSlot(String description, String timeRange) {
        this.description = description;
        this.timeRange = timeRange;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getTimeRange() {
        return timeRange;
    }
}
