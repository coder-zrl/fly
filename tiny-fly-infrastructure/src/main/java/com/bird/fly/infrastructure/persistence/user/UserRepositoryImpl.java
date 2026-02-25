package com.bird.fly.infrastructure.persistence.user;

import com.bird.fly.domain.user.entity.User;
import com.bird.fly.domain.user.enums.UserStatus;
import com.bird.fly.domain.user.repository.UserRepository;

import java.time.LocalDateTime;
import com.bird.fly.infrastructure.persistence.user.cache.UserCache;
import com.bird.fly.infrastructure.persistence.user.po.UserPO;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import static com.bird.fly.infrastructure.persistence.user.po.table.UserPOTableDef.USER_P_O;

/**
 * 用户仓储实现
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@Repository
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserCache userCache;

    @Override
    public User save(User user) {
        UserPO po = toPO(user);
        if (po.getId() == null) {
            userMapper.insert(po);
            user.setId(po.getId());  // 回填自增ID
        } else {
            userMapper.update(po);
        }
        return user;
    }

    @Override
    public User findById(Long id) {
        UserPO po = userMapper.selectOneById(id);
        return toEntity(po);
    }

    @Override
    public User findByUsername(String username) {
        QueryWrapper query = QueryWrapper.create()
                .where(USER_P_O.USERNAME.eq(username));
        UserPO po = userMapper.selectOneByQuery(query);
        return toEntity(po);
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    @Override
    public boolean existsInCache(Long userId, String username) {
        return userCache.exists(userId, username);
    }

    @Override
    public void updateLastLogin(Long userId, LocalDateTime loginTime, String loginIp) {
        UserPO po = UserPO.builder()
                .id(userId)
                .lastLoginAt(loginTime)
                .lastLoginIp(loginIp)
                .build();
        userMapper.update(po, true); // true 表示忽略 null 值
    }

    // ========== PO <-> Entity 转换 ==========

    private UserPO toPO(User user) {
        if (user == null) {
            return null;
        }
        return UserPO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .status(user.getStatus() != null ? user.getStatus().name() : null)
                .build();
    }

    private User toEntity(UserPO po) {
        if (po == null) {
            return null;
        }
        return User.builder()
                .id(po.getId())
                .username(po.getUsername())
                .password(po.getPassword())
                .status(po.getStatus() != null ? UserStatus.valueOf(po.getStatus()) : null)
                .build();
    }
}
