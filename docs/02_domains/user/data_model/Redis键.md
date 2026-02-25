# Redis 键索引

> 每条：key 模式 + 数据类型 + TTL + 用途 + 代码来源。

## 键列表

| Key 模式 | 类型 | TTL | 用途 | 代码来源 |
|----------|------|-----|------|----------|
| `user:{userId}` | String | 30min | 用户信息缓存 | `UserCache.java` |

---

## 数据结构详情

### user:{userId}

- **类型**：String（JSON）
- **TTL**：30min
- **用途**：缓存用户基础信息，减少数据库查询

```json
{
  "id": 1,
  "username": "zhangsan",
  "nickname": "张三",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "avatar": "https://xxx.com/avatar.jpg",
  "status": "ACTIVE",
  "lastLoginAt": "2024-01-15 10:30:00",
  "lastLoginIp": "192.168.1.1"
}
```

---

## 代码入口

| 功能 | 文件 |
|------|------|
| Redis 连接 | `fly-infrastructure/redis/RedisClusters.java` |
| 命名空间 | `fly-infrastructure/redis/RedisNameSpace.java` |
| 分布式锁 | `fly-infrastructure/redis/RedisLockUtils.java` |
| 用户缓存 | `fly-infrastructure/persistence/user/cache/UserCache.java` |
