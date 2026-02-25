# User 领域 - HTTP/RPC 接口

> 本领域对外提供的接口。

---

## HTTP API

### Swagger 文档

- **运行时访问**：http://localhost:10001/doc.html

### 接口列表

| 端点 | 方法 | 说明 | 所属功能 |
|------|------|------|----------|
| `/api/user/register` | POST | 用户注册 | [001-用户注册](../features/001-用户注册/) |
| `/api/user/{id}` | GET | 获取用户信息（需登录） | — |

### 通用说明

**响应格式**：
```json
{
  "code": 0,
  "message": "success",
  "data": { ... },
  "traceId": "xxx"
}
```

**认证**：
- 需要登录的接口使用 `@LoginRequired` 注解
- Token 通过 `Authorization: Bearer {token}` 头传递
- 详见：[JWT鉴权](../../../03_capabilities/01_JWT鉴权.md)

---

## RPC 服务

| 服务 | 说明 | 代码位置 |
|------|------|----------|
| `UserRpcService` | 用户 RPC 服务接口 | `fly-interfaces/.../rpc/user/UserRpcService.java` |

---

## 代码入口

| 类型 | 路径 |
|------|------|
| Controller | `fly-interfaces/.../api/user/UserController.java` |
| RPC Service | `fly-interfaces/.../rpc/user/UserRpcService.java` |
| Request DTO | `fly-application/.../user/dto/request/` |
| Response DTO | `fly-application/.../user/dto/response/` |
