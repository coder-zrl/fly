# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 提供在此仓库中工作的指导。

## 构建与测试命令

```bash
# 构建所有模块
mvn clean install

# 跳过测试构建
mvn clean install -DskipTests

# 运行应用
mvn spring-boot:run -pl tiny-fly-starter

# 运行所有测试
mvn test

# 运行单个测试类
mvn test -pl tiny-fly-infrastructure -Dtest=ObjectMapperUtilsTest

# 运行单个测试方法
mvn test -pl tiny-fly-starter -Dtest=StartApplicationTests#contextLoads
```

## 架构

这是一个 DDD（领域驱动设计）四层架构的 Spring Boot 脚手架，具有严格的依赖规则。

### 模块依赖流向

```
tiny-fly-starter → tiny-fly-interfaces → tiny-fly-application → tiny-fly-domain
                          ↓                      ↓                    ↑
                   tiny-fly-infrastructure ──────────────────────────┘
                                                 ↑
                                          tiny-fly-common（所有模块可依赖）
```

### 模块职责

| 模块 | 层 | 职责 |
|------|-----|------|
| `tiny-fly-common` | 公共层 | 通用工具、异常、错误码、注解。**所有模块可依赖，保持轻量。** |
| `tiny-fly-domain` | 领域层 | 核心业务逻辑、实体、领域服务、仓储接口。**仅依赖 common。** |
| `tiny-fly-application` | 应用层 | 用例编排、DTO、装配器。依赖领域层。 |
| `tiny-fly-infrastructure` | 基础设施层 | 技术实现：持久化、认证、Redis、MQ 生产者、Web 配置。实现领域层接口。 |
| `tiny-fly-interfaces` | 接口层 | 入口：HTTP 控制器、gRPC 服务、MQ 消费者。 |
| `tiny-fly-starter` | 启动模块 | Spring Boot 应用入口和配置。 |

### 关键模式

**Entity 与 PO 分离**
- `User`（Entity）在 `tiny-fly-domain`：纯 POJO，无 ORM 注解
- `UserPO` 在 `tiny-fly-infrastructure`：MyBatis-Flex 注解，数据库映射
- 转换逻辑在 `UserRepositoryImpl` 中

**依赖倒置**
- `UserRepository` 接口定义在 `tiny-fly-domain`
- `UserRepositoryImpl` 实现在 `tiny-fly-infrastructure`

### 包结构

```
com.bird.fly.common/
├── annotation/      # 通用注解（@DistributedLock, @TimeWatcher 等）
├── error/           # 错误码枚举（ServiceErrors）
├── exception/       # 统一异常（ServiceException）
└── util/            # 轻量工具类（TraceIdUtils, ObjectMapperUtils）

com.bird.fly.domain.<domain>/
├── entity/          # 领域实体
├── service/         # 领域服务
├── repository/      # 仓储接口
├── event/           # 领域事件
└── enums/           # 领域枚举

com.bird.fly.application.<domain>/
├── dto/request/     # 请求 DTO
├── dto/response/    # 响应 DTO (VO)
├── assembler/       # Entity ↔ DTO 转换
└── *ApplicationService.java

com.bird.fly.infrastructure/
├── persistence/<domain>/  # 仓储实现、Mapper、PO
├── auth/            # 认证配置
├── redis/           # Redis 工具
├── web/             # Web 配置、过滤器、异常处理
└── common/          # 切面实现、重依赖工具类（ProtoUtils 等）

com.bird.fly.interfaces/
├── api/<domain>/    # HTTP 控制器
├── rpc/<domain>/    # gRPC 服务
└── mq/consumer/     # MQ 消费者
```

## 编程规范

### 异常与错误码

**错误码定义位置**
- 统一在 `tiny-fly-common` 模块的 `ServiceErrors` 枚举中定义
- 按模块分段：通用(1-999)、用户(1001-1999)、订单(2001-2999)...

**错误码使用方式**
```java
// 定义错误码（ServiceErrors.java）
public enum ServiceErrors {
    UNAUTHORIZED(401, "未登录或登录已过期"),
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    ;

    // ... 构造函数和 toException() 方法
}

// 使用方式：抛出异常
throw ServiceErrors.USER_NOT_FOUND.toException();
```

**异常处理**
- 业务异常统一使用 `ServiceException`
- 全局异常处理在 `GlobalExceptionHandler` 中

### tiny-fly-common 模块规范

**放什么**
- 异常类（ServiceException）
- 错误码（ServiceErrors）
- 纯注解（无依赖或仅依赖 JDK）
- 极简工具类（仅依赖 slf4j、hutool、commons-lang3 等轻量库）

**不放什么**
- 依赖 Spring AOP 的切面实现 → 放 infrastructure
- 依赖 Redis/gRPC/重框架的工具 → 放 infrastructure
- 业务相关的类 → 放对应的业务模块

### 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 测试方法 | 驼峰命名 | `loginWithValidCredentials()` |
| 错误码枚举 | 大写下划线 | `USER_NOT_FOUND` |
| 包名 | 小写 | `com.bird.fly.domain.user` |
| 数据库表名 | 直接按表作用命名，**不加 `t_` 前缀** | `user`、`user_login_log`、`order` |

## 文档

详细文档位于 `docs/` 目录，按以下结构组织：

### 目录职责

| 目录 | 职责 | 放什么 |
|------|------|--------|
| `docs/00_brainstorming/` | 需求讨论 | 想法、讨论记录、方案设计、执行计划 |
| `docs/01_index/` | 全局索引 | 链接清单（指向各领域） |
| `docs/02_domains/` | 领域知识 | 领域概览、功能、接口、事件、数据模型 |
| `docs/03_infrastructure/` | 基础设施 | Sa-Token、分布式锁等可复用能力 |
| `docs/04_dependencies/` | 外部依赖 | 第三方服务接入文档 |
| `docs/05_templates/` | 文档模板 | 技术方案模板等 |

**重要**：与 AI 讨论得到的方案设计、执行计划等临时文档，统一放在 `docs/00_brainstorming/` 目录下，不要放在 `plans/` 或其他目录。

### 查文档顺序

```
docs/01_index/README.md → 02_domains/<domain>/01_领域概览.md → features/001-xxx/01_功能概述.md → 02_技术方案.md → 代码
```

### 快速定位

| 我想...                 | 去哪找 |
|-----------------------|--------|
| 找某个业务领域               | `docs/02_domains/<domain>/01_领域概览.md` |
| 找某个功能                 | `docs/02_domains/<domain>/features/001-xxx/01_功能概述.md` |
| 找 HTTP/RPC 接口         | `docs/02_domains/<domain>/interfaces/api.md` |
| 找领域事件                 | `docs/02_domains/<domain>/interfaces/events.md` |
| 找数据库表/Redis           | `docs/02_domains/<domain>/data_model/` |
| 找基础设施                 | `docs/03_infrastructure/` |
| 找外部依赖                 | `docs/04_dependencies/` |
| 找与AI讨论记录/临时方案设计/待执行计划 | `docs/00_brainstorming/` |
| 找文档模板                 | `docs/05_templates/` |

### 新建文档

**新建领域：**
```
docs/02_domains/<domain>/
├── 01_领域概览.md    # 必须：边界、术语、不变量、功能列表、快速入口
├── interfaces/       # 必须：接口和事件正文
│   ├── api.md
│   └── events.md
├── data_model/       # 可选：有表才建
└── features/         # 必须
```

**新建功能：**
```
docs/02_domains/<domain>/features/001-功能名/
├── 01_功能概述.md    # 必须：功能入口，背景目标、关联链接
├── 02_技术方案.md    # 必须：流程、代码入口、异常处理
├── uml/              # 可选：时序图等
└── archived/         # 可选：历史版本
```

### 文件命名规则

| 类型 | 规则 | 示例 |
|------|------|------|
| 一级目录 | `00_`、`01_`... 编号 | `00_brainstorming/`、`01_index/` |
| 子文件夹 | 不编号 | `data_model/`、`features/`、`interfaces/` |
| 功能目录 | `001-`、`002-`... 编号 | `001-用户注册/`、`002-用户登录/` |
| 入口文件 | 带编号 | `01_领域概览.md`、`01_功能概述.md` |

### 唯一正文原则（避免双写）

| 内容类型 | 正文位置 | 索引位置（只放链接） |
|----------|----------|----------------------|
| HTTP/RPC 接口 | `docs/02_domains/<domain>/interfaces/api.md` | `docs/01_index/01_HTTP-RPC接口索引.md` |
| 领域事件 | `docs/02_domains/<domain>/interfaces/events.md` | `docs/01_index/02_领域事件索引.md` |
| 数据库表 | `docs/02_domains/<domain>/data_model/数据库表.md` | — |

### 文档变更规则

| 变更类型 | 更新哪里 |
|----------|----------|
| 新增/修改 HTTP API | `docs/02_domains/<domain>/interfaces/api.md` |
| 新增/修改领域事件 | `docs/02_domains/<domain>/interfaces/events.md` |
| 新增/修改数据库表 | `docs/02_domains/<domain>/data_model/数据库表.md` |
| 功能重大变更 | `archived/` 归档旧版本，更新 `02_技术方案.md` |
| 领域规则变更 | `01_领域概览.md` |
| 新增领域 | `docs/01_index/` 添加链接 |
