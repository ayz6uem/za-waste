package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "登录请求")
public class LoginDTO implements Serializable {
    
    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号", required = true)
    private String phone;
    
    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", required = true)
    private String password;
    
    @Schema(description = "用户类型: resident/supervisor/admin")
    private String userType;
}
