package com.za.waste.service;

import com.za.waste.common.enums.DisposalMethod;
import com.za.waste.common.enums.QualityLevel;
import com.za.waste.common.exception.BusinessException;
import com.za.waste.common.result.BusinessCode;
import com.za.waste.dao.mapper.DisposalRecordMapper;
import com.za.waste.dao.mapper.WasteCategoryMapper;
import com.za.waste.entity.DisposalRecord;
import com.za.waste.entity.WasteCategory;
import com.za.waste.entity.dto.DisposalRecordDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisposalService {
    
    private final DisposalRecordMapper disposalRecordMapper;
    private final WasteCategoryMapper categoryMapper;
    private final PointsService pointsService;
    
    @Transactional(rollbackFor = Exception.class)
    public DisposalRecord recordDisposal(DisposalRecordDTO dto, Long supervisorId, String supervisorName) {
        WasteCategory category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException(BusinessCode.CATEGORY_NOT_FOUND);
        }
        
        QualityLevel qualityLevel = dto.getQualityLevel() != null 
                ? dto.getQualityLevel() 
                : QualityLevel.QUALIFIED;
        
        int points = pointsService.calculatePoints(dto.getWeight(), category, qualityLevel);
        
        DisposalRecord record = new DisposalRecord();
        record.setResidentId(dto.getResidentId());
        record.setCategoryId(dto.getCategoryId());
        record.setWeight(dto.getWeight());
        record.setPoints(points);
        record.setSupervisorId(supervisorId);
        record.setSupervisorName(supervisorName);
        record.setDisposalMethod(dto.getDisposalMethod() != null 
                ? dto.getDisposalMethod() 
                : DisposalMethod.RESIDENT_DROP_OFF);
        record.setQualityLevel(qualityLevel);
        record.setQualityMultiplier(qualityLevel.getMultiplier());
        record.setImageUrl(dto.getImageUrl());
        record.setLocation(dto.getLocation());
        record.setRemark(dto.getRemark());
        record.setVerifiedAt(LocalDateTime.now());
        
        disposalRecordMapper.insert(record);
        
        if (points > 0) {
            int actualPoints = pointsService.addPoints(
                    dto.getResidentId(), 
                    points, 
                    "垃圾分类投放", 
                    record.getId()
            );
            record.setPoints(actualPoints);
            disposalRecordMapper.updateById(record);
        }
        
        log.info("Disposal recorded: resident={}, category={}, weight={}, points={}", 
                dto.getResidentId(), dto.getCategoryId(), dto.getWeight(), record.getPoints());
        
        return record;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public DisposalRecord recordSelfDisposal(DisposalRecordDTO dto) {
        return recordDisposal(dto, null, "智能垃圾箱");
    }
    
    public List<DisposalRecord> getMyRecords(Long residentId, int limit) {
        return disposalRecordMapper.findByResidentId(residentId, limit);
    }
    
    public List<DisposalRecord> getTodayRecordsBySupervisor(Long supervisorId) {
        return disposalRecordMapper.findTodayBySupervisorId(supervisorId);
    }
}
