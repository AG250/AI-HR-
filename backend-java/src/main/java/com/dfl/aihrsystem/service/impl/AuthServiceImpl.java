package com.dfl.aihrsystem.service.impl;

import com.dfl.aihrsystem.constant.JwtClaimsConstant;
import com.dfl.aihrsystem.constant.MessageConstant;
import com.dfl.aihrsystem.dto.ChangePasswordRequest;
import com.dfl.aihrsystem.dto.LoginRequest;
import com.dfl.aihrsystem.dto.RegisterRequest;
import com.dfl.aihrsystem.entity.User;
import com.dfl.aihrsystem.exception.AccountNotFoundException;
import com.dfl.aihrsystem.exception.PasswordErrorException;
import com.dfl.aihrsystem.exception.UsernameAlreadyExistsException;
import com.dfl.aihrsystem.mapper.UserMapper;
import com.dfl.aihrsystem.properties.JwtProperties;
import com.dfl.aihrsystem.service.AuthService;
import com.dfl.aihrsystem.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtProperties jwtProperties;

    @Autowired
    public AuthServiceImpl(UserMapper userMapper, JwtProperties jwtProperties) {
        this.userMapper = userMapper;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 用户注册
     * @param request 注册请求
     */
    @Override
    public void register(RegisterRequest request) {
        // 1. 检查用户名是否存在
        if (userMapper.findByUsername(request.getUsername()) != null) {
            throw new UsernameAlreadyExistsException(com.dfl.aihrsystem.constant.MessageConstant.USERNAME_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        // 2. 对密码进行加密处理
        user.setPassword(DigestUtils.md5DigestAsHex(request.getPassword().getBytes()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
    }

    /**
     * 用户登录
     * @param request 登录请求，包含用户名和密码
     * @return JWT令牌
     */
    @Override
    public String login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        String username = request.getUsername();
        String password = request.getPassword();
        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (user == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        // 简单的密码校验，实际项目中应使用更安全的加密方式，如BCrypt
        //密码比对
        //进行md5加密，然后再进行比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(user.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());

        return JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims);
    }

    /**
     * 用户退出
     * 服务端JWT是无状态的，退出通常由客户端删除Token实现。
     * 此处可以添加逻辑到黑名单，以使Token立即失效。
     */
    @Override
    public void logout() {
        // 服务端可以记录日志或将当前token加入黑名单
    }

    /**
     * 修改密码
     * @param request 修改密码请求
     */
    @Override
    public void changePassword(ChangePasswordRequest request) {
        User user = userMapper.findByUsername(request.getUsername());

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 校验旧密码
        if (!user.getPassword().equals(DigestUtils.md5DigestAsHex(request.getOldPassword().getBytes()))) {
            throw new RuntimeException("旧密码错误");
        }

        // 更新为新密码（同样使用MD5加密，建议更换）
        user.setPassword(DigestUtils.md5DigestAsHex(request.getNewPassword().getBytes()));
        userMapper.update(user);
    }
}
