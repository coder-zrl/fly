package com.bird.fly.interfaces.api.user;

import com.bird.fly.application.user.UserApplicationService;
import com.bird.fly.application.user.dto.request.UserLoginRequest;
import com.bird.fly.application.user.dto.request.UserRegisterRequest;
import com.bird.fly.application.user.dto.response.UserLoginResponse;
import com.bird.fly.application.user.dto.response.UserVO;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.bird.fly.common.annotation.DistributedLock;
import com.bird.fly.common.annotation.LockKey;
import com.bird.fly.common.annotation.TimeWatcher;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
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

    @PostMapping("/login")
    @TimeWatcher
    public UserLoginResponse login(@Valid @RequestBody UserLoginRequest request, HttpServletRequest httpRequest) {
        String loginIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        return userApplicationService.login(request, loginIp, userAgent);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @GetMapping("/{id}")
    @SaCheckLogin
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
    @SaCheckLogin
    public void testUserId() {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("userId:{}", userId);
    }

    @GetMapping("/testRedisLock")
    @DistributedLock
    public void testRedisLock(@LockKey Long userId, String username, @LockKey String password) {
        log.info("testRedisLock userId:{}, username:{}, password:{}", userId, username, password);
    }
}
