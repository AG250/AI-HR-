package com.dfl.aihrsystem.controller;

import com.dfl.aihrsystem.common.ApiResponse;
import com.dfl.aihrsystem.dto.ChangePasswordRequest;
import com.dfl.aihrsystem.dto.LoginRequest;
import com.dfl.aihrsystem.dto.RegisterRequest;
import com.dfl.aihrsystem.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册
     * @param request 包含用户名、密码和邮箱的请求体
     * @return 成功响应
     */
    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success();
    }

    /**
     * 用户登录
     * @param request 包含用户名和密码的请求体
     * @return 包含JWT令牌的响应
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return ApiResponse.success(data);
    }

    /**
     * 用户退出
     * @return 成功响应
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.success();
    }

    /**
     * 修改密码
     * @param request 包含用户名、旧密码和新密码的请求体
     * @return 成功响应
     */
    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.success();
    }
}
