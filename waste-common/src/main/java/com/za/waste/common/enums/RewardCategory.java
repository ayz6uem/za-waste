package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "商品分类")
public enum RewardCategory {
    
    @Schema(description = "日用品")
    DAILY_GOODS("日用品"),
    
    @Schema(description = "食品")
    FOOD("食品"),
    
    @Schema(description = "优惠券")
    COUPON("优惠券"),
    
    @Schema(description = "服务")
    SERVICE("服务");
    
    private final String description;
    
    RewardCategory(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
