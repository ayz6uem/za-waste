package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录响应")
public class LoginVO implements Serializable {
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "用户名/姓名")
    private String name;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "角色")
    private String role;
    
    @Schema(description = "JWT Token")
    private String token;
    
    @Schema(description = "Token过期时间")
    private Long expiresAt;
}
