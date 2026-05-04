package com.za.waste.entity.dto;

import com.za.waste.common.enums.ResidentLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "居民信息响应")
public class ResidentProfileVO implements Serializable {
    
    @Schema(description = "居民ID")
    private Long id;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "社区ID")
    private Long communityId;
    
    @Schema(description = "社区名称")
    private String communityName;
    
    @Schema(description = "楼栋ID")
    private Long buildingId;
    
    @Schema(description = "单元号")
    private String unitNo;
    
    @Schema(description = "户号")
    private String householdId;
    
    @Schema(description = "家庭成员数")
    private Integer memberCount;
    
    @Schema(description = "当前积分余额")
    private Integer pointsBalance;
    
    @Schema(description = "累计获得积分")
    private Integer totalPointsEarned;
    
    @Schema(description = "累计使用积分")
    private Integer totalPointsUsed;
    
    @Schema(description = "居民等级")
    private ResidentLevel level;
    
    @Schema(description = "等级描述")
    private String levelDescription;
    
    @Schema(description = "下一级所需积分")
    private Integer nextLevelPoints;
    
    @Schema(description = "注册时间")
    private LocalDateTime registeredAt;
    
    @Schema(description = "即将过期的积分")
    private Integer expiringPoints;
}
