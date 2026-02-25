package com.bird.fly.application.user.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户注册请求
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Data
public class UserRegisterRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
