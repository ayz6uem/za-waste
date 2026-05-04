package com.za.waste.service;

import com.za.waste.common.constant.Constants;
import com.za.waste.common.enums.QualityLevel;
import com.za.waste.common.enums.ResidentLevel;
import com.za.waste.common.exception.BusinessException;
import com.za.waste.dao.mapper.PointsRecordMapper;
import com.za.waste.dao.mapper.ResidentMapper;
import com.za.waste.entity.PointsRecord;
import com.za.waste.entity.Resident;
import com.za.waste.entity.WasteCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsServiceTest {
    
    @Mock
    private ResidentMapper residentMapper;
    
    @Mock
    private PointsRecordMapper pointsRecordMapper;
    
    @InjectMocks
    private PointsService pointsService;
    
    private WasteCategory category;
    private Resident resident;
    
    @BeforeEach
    void setUp() {
        category = new WasteCategory();
        category.setId(1L);
        category.setName("可回收物");
        category.setPointsMultiplier(new BigDecimal("10"));
        
        resident = new Resident();
        resident.setId(1L);
        resident.setName("测试用户");
        resident.setPointsBalance(100);
        resident.setTotalPointsEarned(100);
        resident.setTotalPointsUsed(0);
        resident.setLevel(ResidentLevel.BRONZE);
    }
    
    @Test
    @DisplayName("测试积分计算 - 合格质量")
    void testCalculatePoints_Qualified() {
        BigDecimal weight = new BigDecimal("2.5");
        QualityLevel quality = QualityLevel.QUALIFIED;
        
        int points = pointsService.calculatePoints(weight, category, quality);
        
        BigDecimal expected = weight
                .multiply(category.getPointsMultiplier())
                .multiply(quality.getMultiplier())
                .setScale(0, RoundingMode.HALF_UP);
        
        assertEquals(expected.intValue(), points);
        assertEquals(25, points);
    }
    
    @Test
    @DisplayName("测试积分计算 - 需改进质量")
    void testCalculatePoints_NeedsImprovement() {
        BigDecimal weight = new BigDecimal("2.5");
        QualityLevel quality = QualityLevel.NEEDS_IMPROVEMENT;
        
        int points = pointsService.calculatePoints(weight, category, quality);
        
        assertEquals(12, points);
    }
    
    @Test
    @DisplayName("测试积分计算 - 不合格质量")
    void testCalculatePoints_Unqualified() {
        BigDecimal weight = new BigDecimal("2.5");
        QualityLevel quality = QualityLevel.UNQUALIFIED;
        
        int points = pointsService.calculatePoints(weight, category, quality);
        
        assertEquals(0, points);
    }
    
    @Test
    @DisplayName("测试积分计算 - 重量为零")
    void testCalculatePoints_ZeroWeight() {
        BigDecimal weight = BigDecimal.ZERO;
        QualityLevel quality = QualityLevel.QUALIFIED;
        
        int points = pointsService.calculatePoints(weight, category, quality);
        
        assertEquals(0, points);
    }
    
    @Test
    @DisplayName("测试积分计算 - 不同分类系数")
    void testCalculatePoints_DifferentCategory() {
        WasteCategory category2 = new WasteCategory();
        category2.setPointsMultiplier(new BigDecimal("5"));
        
        BigDecimal weight = new BigDecimal("2.5");
        QualityLevel quality = QualityLevel.QUALIFIED;
        
        int points = pointsService.calculatePoints(weight, category2, quality);
        
        assertEquals(12, points);
    }
    
    @Test
    @DisplayName("测试获取今日获得积分")
    void testGetTodayEarnedPoints() {
        when(pointsRecordMapper.getTodayEarnedPoints(anyLong())).thenReturn(50);
        
        int result = pointsService.getTodayEarnedPoints(1L);
        
        assertEquals(50, result);
        verify(pointsRecordMapper).getTodayEarnedPoints(1L);
    }
    
    @Test
    @DisplayName("测试获取即将过期积分")
    void testGetExpiringPoints() {
        when(pointsRecordMapper.getExpiringPoints(anyLong())).thenReturn(30);
        
        int result = pointsService.getExpiringPoints(1L);
        
        assertEquals(30, result);
        verify(pointsRecordMapper).getExpiringPoints(1L);
    }
    
    @Test
    @DisplayName("测试ResidentLevel等级判断")
    void testResidentLevelFromTotalPoints() {
        assertEquals(ResidentLevel.BRONZE, ResidentLevel.fromTotalPoints(0));
        assertEquals(ResidentLevel.BRONZE, ResidentLevel.fromTotalPoints(999));
        
        assertEquals(ResidentLevel.SILVER, ResidentLevel.fromTotalPoints(1000));
        assertEquals(ResidentLevel.SILVER, ResidentLevel.fromTotalPoints(4999));
        
        assertEquals(ResidentLevel.GOLD, ResidentLevel.fromTotalPoints(5000));
        assertEquals(ResidentLevel.GOLD, ResidentLevel.fromTotalPoints(19999));
        
        assertEquals(ResidentLevel.GREEN_HERO, ResidentLevel.fromTotalPoints(20000));
        assertEquals(ResidentLevel.GREEN_HERO, ResidentLevel.fromTotalPoints(100000));
    }
    
    @Test
    @DisplayName("测试QualityLevel系数")
    void testQualityLevelMultiplier() {
        assertEquals(new BigDecimal("1.0"), QualityLevel.QUALIFIED.getMultiplier());
        assertEquals(new BigDecimal("0.5"), QualityLevel.NEEDS_IMPROVEMENT.getMultiplier());
        assertEquals(BigDecimal.ZERO, QualityLevel.UNQUALIFIED.getMultiplier());
    }
    
    @Test
    @DisplayName("测试QualityLevel fromCode")
    void testQualityLevelFromCode() {
        assertEquals(QualityLevel.QUALIFIED, QualityLevel.fromCode("QUALIFIED"));
        assertEquals(QualityLevel.NEEDS_IMPROVEMENT, QualityLevel.fromCode("NEEDS_IMPROVEMENT"));
        assertEquals(QualityLevel.UNQUALIFIED, QualityLevel.fromCode("UNQUALIFIED"));
        assertEquals(QualityLevel.QUALIFIED, QualityLevel.fromCode("INVALID"));
    }
}
