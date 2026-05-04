package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "兑换状态")
public enum RedemptionStatus {
    
    @Schema(description = "待确认")
    PENDING("待确认"),
    
    @Schema(description = "已确认")
    CONFIRMED("已确认"),
    
    @Schema(description = "已送达")
    DELIVERED("已送达"),
    
    @Schema(description = "已取消")
    CANCELLED("已取消");
    
    private final String description;
    
    RedemptionStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }
}
