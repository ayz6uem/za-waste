package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "投放方式")
public enum DisposalMethod {
    
    @Schema(description = "居民投放")
    RESIDENT_DROP_OFF("居民投放"),
    
    @Schema(description = "督导员上门收取")
    SUPERVISOR_PICKUP("督导员上门收取"),
    
    @Schema(description = "智能垃圾箱")
    SMART_BIN("智能垃圾箱");
    
    private final String description;
    
    DisposalMethod(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
