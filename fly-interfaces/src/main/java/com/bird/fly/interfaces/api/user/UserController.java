package com.bird.fly.interfaces.api.user;

import com.bird.fly.application.user.UserApplicationService;
import com.bird.fly.application.user.dto.request.UserRegisterRequest;
import com.bird.fly.application.user.dto.response.UserVO;
import com.bird.fly.infrastructure.common.annotation.DistributedLock;
import com.bird.fly.infrastructure.common.annotation.LockKey;
import com.bird.fly.infrastructure.common.annotation.LoginRequired;
import com.bird.fly.infrastructure.common.annotation.TimeWatcher;
import com.bird.fly.infrastructure.common.annotation.UserId;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户接口
 * @author coder-zrl@qq.com
 * Created on 2023-12-05
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserApplicationService userApplicationService;

    @PostMapping("/register")
    @TimeWatcher
    public UserVO register(@Valid @RequestBody UserRegisterRequest request) {
        return userApplicationService.register(request);
    }

    @GetMapping("/{id}")
    @LoginRequired
    public UserVO getUser(@PathVariable Long id) {
        return userApplicationService.getById(id);
    }

    @GetMapping("/testTraceId")
    public void testTraceId() {
        log.debug("testTraceId");
        log.info("testTraceId");
        log.warn("testTraceId");
        log.error("testTraceId");
    }

    @GetMapping("/testUserId")
    public void testUserId(@UserId Long userId) {
        log.info("userId:{}", userId);
    }

    @GetMapping("/testRedisLock")
    @DistributedLock
    public void testRedisLock(@LockKey Long userId, String username, @LockKey String password) {
        log.info("testRedisLock userId:{}, username:{}, password:{}", userId, username, password);
    }
}
