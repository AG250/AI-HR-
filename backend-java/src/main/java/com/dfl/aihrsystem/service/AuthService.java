package com.dfl.aihrsystem.service;

import com.dfl.aihrsystem.dto.ChangePasswordRequest;
import com.dfl.aihrsystem.dto.LoginRequest;
import com.dfl.aihrsystem.dto.RegisterRequest;

public interface AuthService {
    /**
     * 用户注册
     * @param request 注册请求
     */
    void register(RegisterRequest request);

    /**
     * 用户登录
     * @param request 登录请求，包含用户名和密码
     * @return JWT令牌
     */
    String login(LoginRequest request);

    /**
     * 用户退出
     * (通常在客户端实现，此处为空实现或记录日志)
     */
    void logout();

    /**
     * 修改密码
     * @param request 修改密码请求
     */
    void changePassword(ChangePasswordRequest request);
}
