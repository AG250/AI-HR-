package com.dfl.aihrsystem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    /**
     * 用户名
     */
    private String username;

    /**
     * 旧密码
     */
    @JsonProperty("old_password")
    private String oldPassword;

    /**
     * 新密码
     */
    @JsonProperty("new_password")
    private String newPassword;
}
