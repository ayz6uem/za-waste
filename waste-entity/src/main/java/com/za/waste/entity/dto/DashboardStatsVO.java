package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据大屏统计")
public class DashboardStatsVO implements Serializable {
    
    @Schema(description = "社区总数")
    private Long totalCommunities;
    
    @Schema(description = "居民总数")
    private Long totalResidents;
    
    @Schema(description = "今日投放人次")
    private Long todayDisposalCount;
    
    @Schema(description = "今日投放总重量(kg)")
    private BigDecimal todayTotalWeight;
    
    @Schema(description = "今日发放积分")
    private Integer todayPointsEarned;
    
    @Schema(description = "累计发放积分")
    private Long totalPointsEarned;
    
    @Schema(description = "累计兑换积分")
    private Long totalPointsUsed;
    
    @Schema(description = "社区参与率")
    private BigDecimal participationRate;
    
    @Schema(description = "各类垃圾重量占比")
    private List<CategoryWeightVO> categoryWeights;
    
    @Schema(description = "兑换排行榜")
    private List<RedemptionRankingVO> redemptionRankings;
    
    @Schema(description = "各社区排名")
    private List<CommunityRankingVO> communityRankings;
    
    @Schema(description = "近7天投放趋势")
    private List<DailyTrendVO> weeklyTrends;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryWeightVO implements Serializable {
        private String categoryName;
        private String categoryColor;
        private BigDecimal weight;
        private BigDecimal percentage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RedemptionRankingVO implements Serializable {
        private Long residentId;
        private String residentName;
        private String building;
        private Long totalRedeemed;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommunityRankingVO implements Serializable {
        private Long communityId;
        private String communityName;
        private BigDecimal avgPoints;
        private BigDecimal totalWeight;
        private Integer rank;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyTrendVO implements Serializable {
        private String date;
        private Long count;
        private BigDecimal weight;
        private Integer points;
    }
}
