package com.bird.fly.application.user.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 用户视图对象
 * @author coder-zrl@qq.com
 * Created on 2023-12-06
 */
@Data
@Builder
public class UserVO {
    private Long id;
    private String username;
}
