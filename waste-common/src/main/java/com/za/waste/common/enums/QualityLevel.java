package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "投放质量等级")
public enum QualityLevel {
    
    @Schema(description = "合格")
    QUALIFIED("合格", new BigDecimal("1.0")),
    
    @Schema(description = "需改进")
    NEEDS_IMPROVEMENT("需改进", new BigDecimal("0.5")),
    
    @Schema(description = "不合格")
    UNQUALIFIED("不合格", BigDecimal.ZERO);
    
    private final String description;
    private final BigDecimal multiplier;
    
    QualityLevel(String description, BigDecimal multiplier) {
        this.description = description;
        this.multiplier = multiplier;
    }
    
    public String getDescription() {
        return description;
    }
    
    public BigDecimal getMultiplier() {
        return multiplier;
    }
    
    public static QualityLevel fromCode(String code) {
        for (QualityLevel level : values()) {
            if (level.name().equalsIgnoreCase(code)) {
                return level;
            }
        }
        return QUALIFIED;
    }
}
