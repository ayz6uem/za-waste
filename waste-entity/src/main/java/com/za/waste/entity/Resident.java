package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.ResidentLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resident")
@Schema(description = "居民信息")
public class Resident extends BaseEntity {
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "密码")
    private String password;
    
    @Schema(description = "社区ID")
    private Long communityId;
    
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
    
    @Schema(description = "注册时间")
    private LocalDateTime registeredAt;
    
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginAt;
    
    @Schema(description = "状态：1正常 0禁用")
    private Integer status;
}
