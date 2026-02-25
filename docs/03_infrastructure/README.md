# Infrastructure（基础设施）

> 目的：快速找到"系统已有能力/积木"及其入口与用法，避免重复造轮子。

## 认证与安全

- [JWT 鉴权](./JWT鉴权.md) — Token 生成/校验/用户注入
- [登录拦截](./JWT鉴权.md) — `@LoginRequired`、`@NoLoginRequired` 注解

## 基础设施

- [分布式锁](./分布式锁.md) — 基于 Redis 的分布式锁
- [链路追踪](./链路追踪.md) — 全局 TraceId 生成与传递

## Web 通用

- [全局异常处理](./全局异常处理.md) — 统一异常捕获与响应
- [响应包装](./响应包装.md) — 统一 API 返回格式
- [耗时监控](./耗时监控.md) — `@TimeWatcher` 方法耗时记录

## 工具类

- [ObjectMapperUtils](./object_mapper.md) — JSON 序列化/反序列化工具
- [ProtoUtils](./proto_utils.md) — Protobuf 工具类
