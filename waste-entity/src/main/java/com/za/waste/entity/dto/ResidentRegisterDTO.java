package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "居民注册请求")
public class ResidentRegisterDTO implements Serializable {
    
    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名", required = true)
    private String name;
    
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号", required = true)
    private String phone;
    
    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", required = true)
    private String password;
    
    @NotNull(message = "社区ID不能为空")
    @Schema(description = "社区ID", required = true)
    private Long communityId;
    
    @Schema(description = "楼栋ID")
    private Long buildingId;
    
    @Schema(description = "单元号")
    private String unitNo;
    
    @Schema(description = "户号")
    private String householdId;
    
    @Positive(message = "家庭成员数必须是正整数")
    @Schema(description = "家庭成员数")
    private Integer memberCount;
}
