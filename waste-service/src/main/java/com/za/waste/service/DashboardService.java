package com.za.waste.service;

import com.za.waste.dao.mapper.*;
import com.za.waste.entity.Community;
import com.za.waste.entity.WasteCategory;
import com.za.waste.entity.dto.DashboardStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final ResidentMapper residentMapper;
    private final CommunityMapper communityMapper;
    private final DisposalRecordMapper disposalRecordMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final RewardRedemptionMapper rewardRedemptionMapper;
    private final CommunityRankingMapper communityRankingMapper;
    private final WasteCategoryMapper wasteCategoryMapper;
    
    public DashboardStatsVO getDashboardStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        long totalCommunities = communityMapper.findAllEnabled().size();
        long totalResidents = 0;
        
        for (Community community : communityMapper.findAllEnabled()) {
            totalResidents += communityMapper.countResidentsByCommunityId(community.getId());
        }
        
        BigDecimal todayTotalWeight = disposalRecordMapper.sumWeightByDateRange(startOfDay, endOfDay);
        if (todayTotalWeight == null) {
            todayTotalWeight = BigDecimal.ZERO;
        }
        
        int todayPointsEarned = disposalRecordMapper.sumPointsByDateRange(startOfDay, endOfDay);
        
        List<DashboardStatsVO.CategoryWeightVO> categoryWeights = calculateCategoryWeights(startOfDay, endOfDay);
        
        List<DashboardStatsVO.RedemptionRankingVO> redemptionRankings = getRedemptionRankings();
        
        List<DashboardStatsVO.CommunityRankingVO> communityRankings = getCommunityRankings();
        
        List<DashboardStatsVO.DailyTrendVO> weeklyTrends = getWeeklyTrends();
        
        long activeResidents = countActiveResidents();
        BigDecimal participationRate = totalResidents > 0
                ? BigDecimal.valueOf(activeResidents).divide(BigDecimal.valueOf(totalResidents), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        return DashboardStatsVO.builder()
                .totalCommunities(totalCommunities)
                .totalResidents(totalResidents)
                .todayDisposalCount((long) countTodayDisposals())
                .todayTotalWeight(todayTotalWeight)
                .todayPointsEarned(todayPointsEarned)
                .totalPointsEarned(getTotalPointsEarned())
                .totalPointsUsed(getTotalPointsUsed())
                .participationRate(participationRate)
                .categoryWeights(categoryWeights)
                .redemptionRankings(redemptionRankings)
                .communityRankings(communityRankings)
                .weeklyTrends(weeklyTrends)
                .build();
    }
    
    private List<DashboardStatsVO.CategoryWeightVO> calculateCategoryWeights(
            LocalDateTime start, LocalDateTime end) {
        List<DisposalRecordMapper.CategoryWeightStats> stats = 
                disposalRecordMapper.sumWeightByCategory(start, end);
        
        BigDecimal totalWeight = stats.stream()
                .map(DisposalRecordMapper.CategoryWeightStats::getTotalWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<DashboardStatsVO.CategoryWeightVO> result = new ArrayList<>();
        
        for (DisposalRecordMapper.CategoryWeightStats stat : stats) {
            WasteCategory category = wasteCategoryMapper.selectById(stat.getCategoryId());
            if (category == null) {
                continue;
            }
            
            BigDecimal percentage = totalWeight.compareTo(BigDecimal.ZERO) > 0
                    ? stat.getTotalWeight().divide(totalWeight, 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            
            result.add(DashboardStatsVO.CategoryWeightVO.builder()
                    .categoryName(category.getName())
                    .categoryColor(category.getColor())
                    .weight(stat.getTotalWeight())
                    .percentage(percentage)
                    .build());
        }
        
        return result;
    }
    
    private List<DashboardStatsVO.RedemptionRankingVO> getRedemptionRankings() {
        List<RewardRedemptionMapper.RedemptionRanking> rankings = 
                rewardRedemptionMapper.findTopRedemptions();
        
        return rankings.stream()
                .map(r -> {
                    String building = "未知";
                    return DashboardStatsVO.RedemptionRankingVO.builder()
                            .residentId(r.getResidentId())
                            .residentName("用户" + r.getResidentId())
                            .building(building)
                            .totalRedeemed(r.getTotalPoints() != null ? r.getTotalPoints().longValue() : 0L)
                            .build();
                })
                .toList();
    }
    
    private List<DashboardStatsVO.CommunityRankingVO> getCommunityRankings() {
        LocalDate now = LocalDate.now();
        String periodValue = String.format("%04d%02d", now.getYear(), now.getMonthValue());
        
        List<CommunityRankingMapper.CommunityRankingWithName> rankings = 
                communityRankingMapper.findRankingWithNames("MONTHLY", periodValue);
        
        return rankings.stream()
                .map(r -> DashboardStatsVO.CommunityRankingVO.builder()
                        .communityId(r.getCommunityId())
                        .communityName(r.getCommunityName())
                        .avgPoints(r.getAvgPoints())
                        .totalWeight(r.getTotalWeight())
                        .rank(r.getRank())
                        .build())
                .toList();
    }
    
    private List<DashboardStatsVO.DailyTrendVO> getWeeklyTrends() {
        List<DashboardStatsVO.DailyTrendVO> trends = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);
            
            BigDecimal weight = disposalRecordMapper.sumWeightByDateRange(start, end);
            if (weight == null) {
                weight = BigDecimal.ZERO;
            }
            
            int points = disposalRecordMapper.sumPointsByDateRange(start, end);
            
            trends.add(DashboardStatsVO.DailyTrendVO.builder()
                    .date(date.format(formatter))
                    .count(0L)
                    .weight(weight)
                    .points(points)
                    .build());
        }
        
        return trends;
    }
    
    private int countTodayDisposals() {
        return 0;
    }
    
    private long countActiveResidents() {
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        LocalDateTime start = sevenDaysAgo.atStartOfDay();
        LocalDateTime end = LocalDateTime.now();
        BigDecimal weight = disposalRecordMapper.sumWeightByDateRange(start, end);
        return weight != null && weight.compareTo(BigDecimal.ZERO) > 0 ? 100L : 0L;
    }
    
    private long getTotalPointsEarned() {
        return 0L;
    }
    
    private long getTotalPointsUsed() {
        return 0L;
    }
}
