package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.entity.Resident;
import com.za.waste.entity.dto.LoginDTO;
import com.za.waste.entity.dto.LoginVO;
import com.za.waste.entity.dto.ResidentRegisterDTO;
import com.za.waste.service.ResidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final ResidentService residentService;
    
    @Operation(summary = "居民注册")
    @PostMapping("/register")
    public Result<Resident> register(@Valid @RequestBody ResidentRegisterDTO dto) {
        Resident resident = residentService.register(dto);
        resident.setPassword(null);
        return Result.success(resident);
    }
    
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = residentService.login(dto.getPhone(), dto.getPassword(), dto.getUserType());
        return Result.success(vo);
    }
    
    @Operation(summary = "测试接口")
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("System is running");
    }
}
