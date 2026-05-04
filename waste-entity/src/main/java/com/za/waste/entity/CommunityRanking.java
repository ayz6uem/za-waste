package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.RankingPeriod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community_ranking")
@Schema(description = "社区排名")
public class CommunityRanking extends BaseEntity {
    
    @Schema(description = "社区ID")
    private Long communityId;
    
    @Schema(description = "排名周期")
    private RankingPeriod period;
    
    @Schema(description = "周期值（如202401表示2024年1月）")
    private String periodValue;
    
    @Schema(description = "平均积分")
    private BigDecimal avgPoints;
    
    @Schema(description = "总重量(kg)")
    private BigDecimal totalWeight;
    
    @Schema(description = "排名")
    private Integer rank;
    
    @Schema(description = "计算时间")
    private LocalDateTime calculatedAt;
}
