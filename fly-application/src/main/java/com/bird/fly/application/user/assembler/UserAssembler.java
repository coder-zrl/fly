package com.bird.fly.application.user.assembler;

import com.bird.fly.application.user.dto.request.UserRegisterRequest;
import com.bird.fly.application.user.dto.response.UserVO;
import com.bird.fly.domain.user.entity.User;

/**
 * 用户对象转换器
 * 职责：DTO ←→ Entity ←→ PO 之间的转换
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
public class UserAssembler {

    /**
     * Entity → VO (返回给前端)
     */
    public static UserVO toVO(User user) {
        if (user == null) {
            return null;
        }
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .build();
    }

    /**
     * Request → Entity (创建领域对象)
     */
    public static User toEntity(UserRegisterRequest request) {
        if (request == null) {
            return null;
        }
        return User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .build();
    }
}
