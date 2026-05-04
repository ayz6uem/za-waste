package com.za.waste.common.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "居民等级")
public enum ResidentLevel {
    
    @Schema(description = "青铜")
    BRONZE("青铜", 0, 999),
    
    @Schema(description = "白银")
    SILVER("白银", 1000, 4999),
    
    @Schema(description = "黄金")
    GOLD("黄金", 5000, 19999),
    
    @Schema(description = "环保英雄")
    GREEN_HERO("环保英雄", 20000, Integer.MAX_VALUE);
    
    private final String description;
    private final int minPoints;
    private final int maxPoints;
    
    ResidentLevel(String description, int minPoints, int maxPoints) {
        this.description = description;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getMinPoints() {
        return minPoints;
    }
    
    public int getMaxPoints() {
        return maxPoints;
    }
    
    public static ResidentLevel fromTotalPoints(int totalPoints) {
        for (ResidentLevel level : values()) {
            if (totalPoints >= level.minPoints && totalPoints <= level.maxPoints) {
                return level;
            }
        }
        return BRONZE;
    }
}
