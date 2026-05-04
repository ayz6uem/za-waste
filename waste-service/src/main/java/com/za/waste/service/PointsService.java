package com.za.waste.service;

import com.za.waste.common.constant.Constants;
import com.za.waste.common.enums.PointsType;
import com.za.waste.common.enums.QualityLevel;
import com.za.waste.common.exception.BusinessException;
import com.za.waste.common.result.BusinessCode;
import com.za.waste.dao.mapper.PointsRecordMapper;
import com.za.waste.dao.mapper.ResidentMapper;
import com.za.waste.entity.PointsRecord;
import com.za.waste.entity.Resident;
import com.za.waste.entity.WasteCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointsService {
    
    private final ResidentMapper residentMapper;
    private final PointsRecordMapper pointsRecordMapper;
    
    public int calculatePoints(BigDecimal weight, WasteCategory category, QualityLevel qualityLevel) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        BigDecimal categoryMultiplier = category.getPointsMultiplier() != null 
                ? category.getPointsMultiplier() 
                : Constants.DEFAULT_CATEGORY_MULTIPLIER;
        
        BigDecimal qualityMultiplier = qualityLevel.getMultiplier();
        
        BigDecimal points = weight
                .multiply(categoryMultiplier)
                .multiply(qualityMultiplier)
                .setScale(0, RoundingMode.HALF_UP);
        
        return points.intValue();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public int addPoints(Long residentId, int points, String reason, Long relatedId) {
        if (points <= 0) {
            return 0;
        }
        
        int todayEarned = pointsRecordMapper.getTodayEarnedPoints(residentId);
        if (todayEarned >= Constants.DAILY_POINTS_LIMIT) {
            log.warn("Resident {} has reached daily points limit: {}", residentId, todayEarned);
            return 0;
        }
        
        int availablePoints = Constants.DAILY_POINTS_LIMIT - todayEarned;
        int actualPoints = Math.min(points, availablePoints);
        
        if (actualPoints <= 0) {
            return 0;
        }
        
        int updated = residentMapper.addPoints(residentId, actualPoints);
        if (updated == 0) {
            throw new BusinessException(BusinessCode.RESIDENT_NOT_FOUND);
        }
        
        Resident resident = residentMapper.selectById(residentId);
        if (resident != null) {
            checkAndUpgradeLevel(resident);
        }
        
        PointsRecord record = new PointsRecord();
        record.setResidentId(residentId);
        record.setType(PointsType.EARNED);
        record.setPoints(actualPoints);
        record.setBalanceAfter(resident != null ? resident.getPointsBalance() + actualPoints : actualPoints);
        record.setRelatedId(relatedId);
        record.setReason(reason);
        record.setExpiresAt(LocalDateTime.now().plusMonths(Constants.POINTS_VALIDITY_MONTHS));
        record.setExpired(false);
        pointsRecordMapper.insert(record);
        
        log.info("Added {} points to resident {}, reason: {}", actualPoints, residentId, reason);
        return actualPoints;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void deductPoints(Long residentId, int points, String reason, Long relatedId) {
        if (points <= 0) {
            return;
        }
        
        Resident resident = residentMapper.selectById(residentId);
        if (resident == null) {
            throw new BusinessException(BusinessCode.RESIDENT_NOT_FOUND);
        }
        
        if (resident.getPointsBalance() < points) {
            throw new BusinessException(BusinessCode.POINTS_INSUFFICIENT);
        }
        
        int updated = residentMapper.deductPoints(residentId, points);
        if (updated == 0) {
            throw new BusinessException(BusinessCode.POINTS_INSUFFICIENT);
        }
        
        PointsRecord record = new PointsRecord();
        record.setResidentId(residentId);
        record.setType(PointsType.USED);
        record.setPoints(-points);
        record.setBalanceAfter(resident.getPointsBalance() - points);
        record.setRelatedId(relatedId);
        record.setReason(reason);
        record.setExpired(false);
        pointsRecordMapper.insert(record);
        
        log.info("Deducted {} points from resident {}, reason: {}", points, residentId, reason);
    }
    
    private void checkAndUpgradeLevel(Resident resident) {
        int totalEarned = resident.getTotalPointsEarned();
        com.za.waste.common.enums.ResidentLevel currentLevel = resident.getLevel();
        com.za.waste.common.enums.ResidentLevel newLevel = 
                com.za.waste.common.enums.ResidentLevel.fromTotalPoints(totalEarned);
        
        if (currentLevel != newLevel && newLevel.ordinal() > currentLevel.ordinal()) {
            resident.setLevel(newLevel);
            residentMapper.updateById(resident);
            log.info("Resident {} upgraded from {} to {}", resident.getId(), currentLevel, newLevel);
        }
    }
    
    public int getTodayEarnedPoints(Long residentId) {
        return pointsRecordMapper.getTodayEarnedPoints(residentId);
    }
    
    public int getExpiringPoints(Long residentId) {
        return pointsRecordMapper.getExpiringPoints(residentId);
    }
}
