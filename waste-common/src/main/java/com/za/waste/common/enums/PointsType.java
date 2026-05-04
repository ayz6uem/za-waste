package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "积分类型")
public enum PointsType {
    
    @Schema(description = "获得积分")
    EARNED("获得积分", "+"),
    
    @Schema(description = "使用积分")
    USED("使用积分", "-"),
    
    @Schema(description = "积分过期")
    EXPIRED("积分过期", "-"),
    
    @Schema(description = "积分调整")
    ADJUSTED("积分调整", "±");
    
    private final String description;
    private final String sign;
    
    PointsType(String description, String sign) {
        this.description = description;
        this.sign = sign;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getSign() {
        return sign;
    }
    
    public boolean isNegative() {
        return "-".equals(sign);
    }
}
