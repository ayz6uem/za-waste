package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supervisor")
@Schema(description = "督导员信息")
public class Supervisor extends BaseEntity {
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "密码")
    private String password;
    
    @Schema(description = "工号")
    private String employeeId;
    
    @Schema(description = "负责社区ID（逗号分隔）")
    private String responsibleCommunities;
    
    @Schema(description = "头像URL")
    private String avatar;
    
    @Schema(description = "注册时间")
    private LocalDateTime registeredAt;
    
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginAt;
    
    @Schema(description = "状态：1正常 0禁用")
    private Integer status;
}
