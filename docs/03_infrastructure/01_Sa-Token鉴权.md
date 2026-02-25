# Capability: Sa-Token 鉴权

## 1) 这是什么（做什么/不做什么）

- **做什么**：基于 Sa-Token 的登录认证、Token 生成与校验、获取当前用户
- **不做什么**：用户认证（密码校验在 domain 层）、权限管理（后续迭代）

## 2) 何时使用 / 何时不要使用

### 使用场景
- 需要登录才能访问的 API
- 需要获取当前登录用户 ID

### 不适用
- 公开 API（如注册、登录）
- 内部 RPC 调用（使用其他认证方式）

## 3) 契约与语义

### 注解

| 注解 | 说明 | 位置 |
|------|------|------|
| `@SaCheckLogin` | 校验是否登录 | 方法/类级别 |
| `@SaCheckRole("admin")` | 校验角色（暂未使用） | 方法级别 |
| `@SaCheckPermission("user:add")` | 校验权限（暂未使用） | 方法级别 |

### Token 格式
- Header：`Authorization: {token}`
- Token 存储：Redis（使用 sa-token-redis-template）

### 错误语义
- Token 缺失/无效：返回 401，消息 "未登录或登录已过期"
- Token 过期：返回 401，消息 "未登录或登录已过期"

## 4) 入口与示例

### 代码入口
- 配置：`tiny-fly-infrastructure/auth/AuthConfiguration.java`
- 全局异常处理：`tiny-fly-infrastructure/web/GlobalExceptionHandler.java`

### 使用示例

```java
// 需要登录的接口
@GetMapping("/{id}")
@SaCheckLogin
public UserVO getUser(@PathVariable Long id) {
    // 获取当前登录用户 ID
    Long currentUserId = StpUtil.getLoginIdAsLong();
    return userApplicationService.getById(id);
}

// 不需要登录的接口（已在 AuthConfiguration 中排除）
@PostMapping("/register")
public UserVO register(@RequestBody UserRegisterRequest request) {
    return userApplicationService.register(request);
}

// 登录并返回 token
StpUtil.login(user.getId());
String token = StpUtil.getTokenValue();
```

### 配置项

```yaml
# application.yml
sa-token:
  token-name: Authorization    # Header 名称
  timeout: 86400               # token 有效期（秒），1天
  active-timeout: -1           # token 临时有效期（-1 不限制）
  is-concurrent: true          # 允许同一账号并发登录
  is-share: false              # 不共享 token
  is-log: true                 # 日志输出
```

### 排除路径配置

在 `AuthConfiguration.java` 中配置不需要登录的路径：

```java
registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
        .addPathPatterns("/**")
        .excludePathPatterns(
                "/api/user/register",
                "/api/user/login",
                "/doc.html/**",
                "/webjars/**",
                "/swagger-resources/**",
                "/v3/api-docs/**",
                "/favicon.ico"
        );
```

## 5) 约束/坑/观测

### 约束
- Token 通过 `Authorization` Header 传递
- 登录成功后需调用 `StpUtil.login(userId)` 生成 token

### 常见坑
- 忘记在 `AuthConfiguration` 中排除公开路径
- 忘记调用 `StpUtil.login()` 导致无法获取 token
- `StpUtil.getLoginIdAsLong()` 在未登录时会抛异常

### 监控
- Sa-Token 自带日志输出（配置 `is-log: true`）

## 6) 依赖

### Maven 依赖

```xml
<!-- Sa-Token 权限认证 -->
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-spring-boot-starter</artifactId>
    <version>1.44.0</version>
</dependency>

<!-- Sa-Token 整合 RedisTemplate -->
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-redis-template</artifactId>
    <version>1.44.0</version>
</dependency>
```

## 7) 被哪些用例/功能使用

- 用户登录（生成 token）
- 获取用户信息接口（需要登录）
- 所有需要登录的业务接口

## 8) 后续迭代（YAGNI）

以下功能暂未实现，待需求明确后再添加：

- [ ] 权限认证 `@SaCheckPermission`
- [ ] 角色认证 `@SaCheckRole`
- [ ] 踢人下线功能
- [ ] 多端登录控制
