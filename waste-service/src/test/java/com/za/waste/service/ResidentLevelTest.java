package com.za.waste.service;

import com.za.waste.common.enums.ResidentLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ResidentLevelTest {
    
    @ParameterizedTest
    @CsvSource({
            "0, BRONZE",
            "500, BRONZE",
            "999, BRONZE",
            "1000, SILVER",
            "3000, SILVER",
            "4999, SILVER",
            "5000, GOLD",
            "10000, GOLD",
            "19999, GOLD",
            "20000, GREEN_HERO",
            "50000, GREEN_HERO",
            "100000, GREEN_HERO"
    })
    @DisplayName("测试居民等级判断")
    void testFromTotalPoints(int totalPoints, ResidentLevel expectedLevel) {
        assertEquals(expectedLevel, ResidentLevel.fromTotalPoints(totalPoints));
    }
    
    @Test
    @DisplayName("测试等级描述")
    void testLevelDescription() {
        assertEquals("青铜", ResidentLevel.BRONZE.getDescription());
        assertEquals("白银", ResidentLevel.SILVER.getDescription());
        assertEquals("黄金", ResidentLevel.GOLD.getDescription());
        assertEquals("环保英雄", ResidentLevel.GREEN_HERO.getDescription());
    }
    
    @Test
    @DisplayName("测试等级积分范围")
    void testLevelPointsRange() {
        assertEquals(0, ResidentLevel.BRONZE.getMinPoints());
        assertEquals(999, ResidentLevel.BRONZE.getMaxPoints());
        
        assertEquals(1000, ResidentLevel.SILVER.getMinPoints());
        assertEquals(4999, ResidentLevel.SILVER.getMaxPoints());
        
        assertEquals(5000, ResidentLevel.GOLD.getMinPoints());
        assertEquals(19999, ResidentLevel.GOLD.getMaxPoints());
        
        assertEquals(20000, ResidentLevel.GREEN_HERO.getMinPoints());
        assertEquals(Integer.MAX_VALUE, ResidentLevel.GREEN_HERO.getMaxPoints());
    }
    
    @Test
    @DisplayName("测试等级升级路径")
    void testLevelUpgradePath() {
        int[] points = {0, 999, 1000, 4999, 5000, 19999, 20000};
        ResidentLevel[] expectedLevels = {
                ResidentLevel.BRONZE,
                ResidentLevel.BRONZE,
                ResidentLevel.SILVER,
                ResidentLevel.SILVER,
                ResidentLevel.GOLD,
                ResidentLevel.GOLD,
                ResidentLevel.GREEN_HERO
        };
        
        for (int i = 0; i < points.length; i++) {
            assertEquals(expectedLevels[i], ResidentLevel.fromTotalPoints(points[i]),
                    "Points: " + points[i]);
        }
    }
}
