# User 领域 - 领域事件

> 本领域发布的领域事件。

---

## 事件列表

| 事件 | 说明 | 所属功能 |
|------|------|----------|
| `UserRegisteredEvent` | 用户注册成功事件 | [001-用户注册](../features/001-用户注册/) |

---

## UserRegisteredEvent

### 基本信息

| 属性 | 值 |
|------|-----|
| 触发时机 | 用户注册成功后 |
| 发布方 | `UserApplicationService.register()` |

### Payload 字段

| 字段 | 类型 | 说明 |
|------|------|------|
| `userId` | Long | 新注册用户 ID |
| `username` | String | 新注册用户名 |

### 生产/消费

| 角色 | 代码位置 |
|------|----------|
| 发布方 | `fly-infrastructure/.../mq/producer/UserEventProducer.java` |
| 消费方 | `fly-interfaces/.../mq/consumer/UserEventConsumer.java` |

### 事件发布模式

```
领域层定义接口 → 基础设施层实现 → 应用层调用

UserEventPublisher (interface)  ←  UserEventProducer (impl)
       ↑
UserApplicationService.register() 调用 publish()
```
