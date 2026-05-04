package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "商品状态")
public enum RewardStatus {
    
    @Schema(description = "可兑换")
    AVAILABLE("可兑换"),
    
    @Schema(description = "已售罄")
    SOLD_OUT("已售罄"),
    
    @Schema(description = "已下架")
    OFF_SHELF("已下架");
    
    private final String description;
    
    RewardStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isAvailable() {
        return this == AVAILABLE;
    }
}
