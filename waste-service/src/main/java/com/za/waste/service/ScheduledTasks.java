package com.za.waste.service;

import com.za.waste.common.enums.PointsType;
import com.za.waste.common.enums.RankingPeriod;
import com.za.waste.dao.mapper.*;
import com.za.waste.entity.CommunityRanking;
import com.za.waste.entity.PointsRecord;
import com.za.waste.entity.Resident;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {
    
    private final PointsRecordMapper pointsRecordMapper;
    private final ResidentMapper residentMapper;
    private final DisposalRecordMapper disposalRecordMapper;
    private final CommunityRankingMapper communityRankingMapper;
    private final CommunityMapper communityMapper;
    
    @Scheduled(cron = "0 0 1 1 * ?")
    @Transactional(rollbackFor = Exception.class)
    public void expirePoints() {
        log.info("Starting points expiration task...");
        
        List<PointsRecord> expiredRecords = pointsRecordMapper.findExpiredRecords();
        
        if (expiredRecords.isEmpty()) {
            log.info("No expired points to process");
            return;
        }
        
        Map<Long, List<PointsRecord>> recordsByResident = expiredRecords.stream()
                .collect(Collectors.groupingBy(PointsRecord::getResidentId));
        
        for (Map.Entry<Long, List<PointsRecord>> entry : recordsByResident.entrySet()) {
            Long residentId = entry.getKey();
            List<PointsRecord> records = entry.getValue();
            
            int totalExpired = records.stream()
                    .mapToInt(PointsRecord::getPoints)
                    .sum();
            
            Resident resident = residentMapper.selectById(residentId);
            if (resident != null && totalExpired > 0) {
                int newBalance = Math.max(0, resident.getPointsBalance() - totalExpired);
                resident.setPointsBalance(newBalance);
                residentMapper.updateById(resident);
                
                for (PointsRecord record : records) {
                    record.setExpired(true);
                    pointsRecordMapper.updateById(record);
                    
                    PointsRecord expirationRecord = new PointsRecord();
                    expirationRecord.setResidentId(residentId);
                    expirationRecord.setType(PointsType.EXPIRED);
                    expirationRecord.setPoints(-record.getPoints());
                    expirationRecord.setBalanceAfter(newBalance);
                    expirationRecord.setRelatedId(record.getId());
                    expirationRecord.setReason("积分过期");
                    expirationRecord.setExpired(false);
                    pointsRecordMapper.insert(expirationRecord);
                }
                
                log.info("Expired {} points for resident {}", totalExpired, residentId);
            }
        }
        
        log.info("Points expiration task completed. Processed {} records", expiredRecords.size());
    }
    
    @Scheduled(cron = "0 0 2 1 * ?")
    @Transactional(rollbackFor = Exception.class)
    public void calculateMonthlyRanking() {
        log.info("Starting monthly ranking calculation...");
        
        LocalDate now = LocalDate.now();
        LocalDate firstDayOfLastMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = now.minusMonths(1).withDayOfMonth(now.minusMonths(1).lengthOfMonth());
        
        String periodValue = firstDayOfLastMonth.format(DateTimeFormatter.ofPattern("yyyyMM"));
        
        List<Long> allCommunityIds = communityMapper.findAllEnabled().stream()
                .map(com.za.waste.entity.Community::getId)
                .toList();
        
        List<CommunityStats> statsList = new ArrayList<>();
        
        for (Long communityId : allCommunityIds) {
            LocalDateTime start = firstDayOfLastMonth.atStartOfDay();
            LocalDateTime end = lastDayOfLastMonth.plusDays(1).atStartOfDay();
            
            BigDecimal totalWeight = disposalRecordMapper.sumWeightByDateRange(start, end);
            if (totalWeight == null) {
                totalWeight = BigDecimal.ZERO;
            }
            
            int totalPoints = disposalRecordMapper.sumPointsByDateRange(start, end);
            int residentCount = communityMapper.countResidentsByCommunityId(communityId);
            
            BigDecimal avgPoints = residentCount > 0 
                    ? BigDecimal.valueOf(totalPoints).divide(BigDecimal.valueOf(residentCount), 2, java.math.RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            
            CommunityStats stats = new CommunityStats();
            stats.setCommunityId(communityId);
            stats.setAvgPoints(avgPoints);
            stats.setTotalWeight(totalWeight);
            statsList.add(stats);
        }
        
        statsList.sort(Comparator.comparing(CommunityStats::getAvgPoints).reversed());
        
        for (int i = 0; i < statsList.size(); i++) {
            CommunityStats stats = statsList.get(i);
            
            CommunityRanking ranking = new CommunityRanking();
            ranking.setCommunityId(stats.getCommunityId());
            ranking.setPeriod(RankingPeriod.MONTHLY);
            ranking.setPeriodValue(periodValue);
            ranking.setAvgPoints(stats.getAvgPoints());
            ranking.setTotalWeight(stats.getTotalWeight());
            ranking.setRank(i + 1);
            ranking.setCalculatedAt(LocalDateTime.now());
            
            communityRankingMapper.insert(ranking);
        }
        
        log.info("Monthly ranking calculation completed. Period: {}", periodValue);
    }
    
    @Data
    public static class CommunityStats {
        private Long communityId;
        private BigDecimal avgPoints;
        private BigDecimal totalWeight;
    }
}
