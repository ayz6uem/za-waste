package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.PointsType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("points_record")
@Schema(description = "积分记录")
public class PointsRecord extends BaseEntity {
    
    @Schema(description = "居民ID")
    private Long residentId;
    
    @Schema(description = "积分类型")
    private PointsType type;
    
    @Schema(description = "积分变化数量（正数为增加，负数为减少）")
    private Integer points;
    
    @Schema(description = "变更后余额")
    private Integer balanceAfter;
    
    @Schema(description = "关联ID（投放记录ID或兑换记录ID）")
    private Long relatedId;
    
    @Schema(description = "变更原因")
    private String reason;
    
    @Schema(description = "过期时间（用于获取积分时记录）")
    private LocalDateTime expiresAt;
    
    @Schema(description = "是否已过期")
    private Boolean expired;
}
