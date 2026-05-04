package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "排名周期")
public enum RankingPeriod {
    
    @Schema(description = "月度")
    MONTHLY("月度"),
    
    @Schema(description = "季度")
    QUARTERLY("季度"),
    
    @Schema(description = "年度")
    YEARLY("年度");
    
    private final String description;
    
    RankingPeriod(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
