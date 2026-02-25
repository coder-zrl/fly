# Bird Fly - Spring Boot 脚手架

一个基于 DDD 四层架构的 Spring Boot 服务脚手架，采用 **Maven 多模块**结构，开箱即用。

---

# Part 1: DDD 入门指南

> 如果你已经熟悉 DDD，可以跳过这部分，直接阅读 [Part 2: 项目实战](#part-2-项目实战)。

## 什么是 DDD？

**DDD（Domain-Driven Design，领域驱动设计）** 是 Eric Evans 在 2003 年提出的一种软件设计方法论。它的核心思想是：

> **将业务逻辑（领域）放在软件设计的核心位置，让代码结构反映业务结构。**

### 为什么需要 DDD？

想象一个场景：你接手了一个电商系统，想要修改「订单超时自动取消」的逻辑。

**传统三层架构下**：
```
Controller → Service → DAO
```
你可能需要在 `OrderService` 中找到相关代码，但这个 Service 可能有 3000 行代码，包含了订单创建、支付、发货、退款等所有逻辑混在一起。

**DDD 架构下**：
```
OrderDomainService.cancelExpiredOrders()
```
业务逻辑集中在领域层，职责清晰，一目了然。

### DDD 解决的核心问题

| 问题 | 传统架构 | DDD 架构 |
|------|----------|----------|
| **业务逻辑散落** | 分散在 Controller、Service、甚至 DAO | 集中在 Domain 层 |
| **Service 膨胀** | 一个 Service 几千行代码 | 按领域拆分，每个类职责单一 |
| **技术绑架业务** | 换数据库要改业务代码 | 业务代码与技术实现完全隔离 |
| **难以测试** | 测试需要启动数据库、Redis | 领域层可纯单元测试 |
| **新人上手难** | 代码结构不反映业务 | 代码即文档，结构即业务 |

## DDD 的核心概念

### 1. 领域（Domain）

**领域**就是你的业务范围。比如：
- 电商系统的领域：用户、商品、订单、支付、物流
- 社交系统的领域：用户、帖子、评论、消息、关注

### 2. 限界上下文（Bounded Context）

同一个词在不同场景下含义不同：
- 「商品」在商品域：名称、价格、库存
- 「商品」在订单域：购买数量、成交价格
- 「商品」在物流域：重量、体积、包装要求

**限界上下文**就是明确「这个概念在这个范围内是什么意思」。

### 3. 实体（Entity）

**有唯一标识**的对象，即使属性完全相同，只要 ID 不同就是不同的实体。

```java
// 用户是实体：ID 为 1 和 ID 为 2 的用户是不同的人，即使名字相同
public class User {
    private Long id;        // 唯一标识
    private String name;
    private String email;
}
```

### 4. 值对象（Value Object）

**没有唯一标识**，通过属性值来判断是否相等。通常是不可变的。

```java
// 地址是值对象：两个完全相同的地址就是同一个地址
public class Address {
    private final String province;
    private final String city;
    private final String street;

    // 值对象通常不可变（没有 setter）
}
```

### 5. 聚合（Aggregate）与聚合根（Aggregate Root）

**聚合**是一组相关对象的集合，作为数据修改的单元。**聚合根**是聚合的入口点。

```
订单聚合：
┌─────────────────────────────────┐
│  Order (聚合根)                  │
│    ├── OrderItem                │
│    ├── OrderItem                │
│    └── ShippingAddress (值对象)  │
└─────────────────────────────────┘

规则：
- 外部只能通过 Order（聚合根）访问 OrderItem
- 不能直接修改 OrderItem，必须通过 Order 的方法
```

### 6. 领域服务（Domain Service）

当业务逻辑不属于任何一个实体时，放在领域服务中。

```java
// 转账逻辑涉及两个账户，不属于任何一个账户实体
public class TransferService {
    public void transfer(Account from, Account to, Money amount) {
        from.debit(amount);   // 扣款
        to.credit(amount);    // 入账
    }
}
```

### 7. 仓储（Repository）

**仓储**是领域对象的「仓库」，负责持久化。领域层只定义接口，不关心具体存到 MySQL 还是 MongoDB。

```java
// Domain 层：只有接口
public interface OrderRepository {
    Order findById(Long id);
    void save(Order order);
}

// Infrastructure 层：具体实现
public class OrderRepositoryImpl implements OrderRepository {
    @Autowired
    private OrderMapper mapper;  // MyBatis

    public Order findById(Long id) {
        OrderPO po = mapper.selectById(id);
        return toEntity(po);  // PO → Entity 转换
    }
}
```

### 8. 领域事件（Domain Event）

当领域中发生了重要的事情时，发布事件通知其他部分。

```java
// 用户注册成功后，发布事件
public class UserRegisteredEvent {
    private Long userId;
    private String email;
    private LocalDateTime registeredAt;
}

// 其他服务可以监听这个事件
// - 发送欢迎邮件
// - 初始化用户积分
// - 推送新手引导
```

## DDD 分层架构详解

### 经典四层架构

```
┌─────────────────────────────────────────────────────────────┐
│                    Interfaces Layer（接口层）                 │
│  职责：与外部世界交互                                          │
│  内容：Controller、RPC、MQ Consumer、WebSocket                │
│  原则：薄薄一层，只做协议转换，不包含业务逻辑                      │
├─────────────────────────────────────────────────────────────┤
│                   Application Layer（应用层）                 │
│  职责：业务编排、流程控制                                       │
│  内容：ApplicationService、DTO、Assembler                     │
│  原则：协调领域对象完成用例，不包含业务规则                        │
├─────────────────────────────────────────────────────────────┤
│                     Domain Layer（领域层）                    │
│  职责：核心业务逻辑                                            │
│  内容：Entity、ValueObject、DomainService、Repository(接口)    │
│  原则：纯业务，不依赖任何框架和技术实现                           │
├─────────────────────────────────────────────────────────────┤
│                Infrastructure Layer（基础设施层）              │
│  职责：技术实现                                                │
│  内容：RepositoryImpl、Mapper、Cache、MQ Producer、外部API     │
│  原则：实现领域层定义的接口，可随时替换技术方案                     │
└─────────────────────────────────────────────────────────────┘
```

### 各层详细职责

#### Interfaces Layer（接口层）

**做什么**：
- 接收外部请求（HTTP、RPC、MQ）
- 参数校验（格式校验，如手机号格式）
- 调用应用层
- 返回响应

**不做什么**：
- ❌ 不包含业务逻辑
- ❌ 不直接操作数据库
- ❌ 不调用领域服务

```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserApplicationService userAppService;

    @PostMapping("/register")
    public UserVO register(@Valid @RequestBody UserRegisterRequest request) {
        // 只做：接收请求 → 调用应用层 → 返回结果
        return userAppService.register(request);
    }
}
```

#### Application Layer（应用层）

**做什么**：
- 实现用例（Use Case）
- 编排领域对象
- 事务控制
- DTO ↔ Entity 转换
- 调用外部服务

**不做什么**：
- ❌ 不包含业务规则（如「订单金额必须大于0」）
- ❌ 不直接操作数据库

```java
@Service
public class UserApplicationService {

    @Autowired
    private UserDomainService userDomainService;

    @Autowired
    private UserEventPublisher eventPublisher;

    @Transactional
    public UserVO register(UserRegisterRequest request) {
        // 1. DTO → Entity
        User user = UserAssembler.toEntity(request);

        // 2. 调用领域服务（业务逻辑在这里）
        User savedUser = userDomainService.register(user);

        // 3. 发布领域事件
        eventPublisher.publish(new UserRegisteredEvent(savedUser.getId()));

        // 4. Entity → VO
        return UserAssembler.toVO(savedUser);
    }
}
```

#### Domain Layer（领域层）⭐ 最核心

**做什么**：
- 定义实体和值对象
- 实现业务规则
- 定义仓储接口
- 定义领域事件

**不做什么**：
- ❌ 不依赖 Spring、MyBatis 等框架
- ❌ 不知道数据存在哪里
- ❌ 不知道 HTTP、RPC 等协议

```java
// 领域实体：纯 POJO，不依赖任何框架
public class User {
    private Long id;
    private String username;
    private String password;
    private UserStatus status;

    // 业务方法
    public void activate() {
        if (this.status != UserStatus.PENDING) {
            throw new DomainException("只有待激活用户才能激活");
        }
        this.status = UserStatus.ACTIVE;
    }
}

// 领域服务：包含业务规则
@Service
public class UserDomainService {

    @Autowired
    private UserRepository userRepository;  // 注入的是接口！

    public User register(User user) {
        // 业务规则：用户名不能重复
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DomainException("用户名已存在");
        }

        // 业务规则：密码必须加密
        user.setPassword(encrypt(user.getPassword()));

        return userRepository.save(user);
    }
}

// 仓储接口：领域层只定义接口
public interface UserRepository {
    User findById(Long id);
    User save(User user);
    boolean existsByUsername(String username);
}
```

#### Infrastructure Layer（基础设施层）

**做什么**：
- 实现仓储接口
- 数据库操作
- 缓存操作
- 消息队列
- 外部 API 调用
- 技术配置

```java
// 实现领域层定义的接口
@Repository
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserCache userCache;

    @Override
    public User findById(Long id) {
        // 1. 先查缓存
        User cached = userCache.get(id);
        if (cached != null) {
            return cached;
        }

        // 2. 查数据库
        UserPO po = userMapper.selectById(id);
        User user = toEntity(po);

        // 3. 写入缓存
        userCache.put(user);

        return user;
    }

    // PO（持久化对象）↔ Entity（领域实体）转换
    private User toEntity(UserPO po) { ... }
    private UserPO toPO(User user) { ... }
}
```

### 依赖规则（最重要！）

```
                    ┌─────────────────┐
                    │   Interfaces    │
                    └────────┬────────┘
                             │ 依赖
                             ▼
                    ┌─────────────────┐
                    │   Application   │
                    └────────┬────────┘
                             │ 依赖
                             ▼
┌─────────────────┐ 依赖 ┌─────────────────┐
│ Infrastructure  │─────►│     Domain      │
└─────────────────┘      └─────────────────┘
        │                        ▲
        │                        │
        └────────实现接口─────────┘
```

**核心原则**：
1. **依赖方向向下**：上层可以依赖下层，下层不能依赖上层
2. **Domain 最纯净**：不依赖任何其他层
3. **依赖倒置**：Infrastructure 依赖 Domain（实现其接口），而不是反过来

### 为什么要依赖倒置？

传统思维：
```
Service → DAO → MySQL
             └→ Redis
```
Service 直接依赖具体的 DAO 实现，换数据库就要改 Service。

DDD 思维：
```
DomainService → Repository（接口）
                     ↑
              RepositoryImpl（实现）
                     │
              ┌──────┴──────┐
           MySQL         MongoDB
```

**好处**：
- 领域层不知道数据存在哪里，只知道有个「仓库」可以存取数据
- 想换 MySQL 为 MongoDB？只需要写一个新的 RepositoryImpl
- 想加缓存？在 RepositoryImpl 里加，领域层无感知

## Entity vs PO 的区别

这是 DDD 中最容易混淆的概念之一：

| 对比项 | Entity（领域实体） | PO（持久化对象） |
|--------|-------------------|-----------------|
| **所在层** | Domain 层 | Infrastructure 层 |
| **职责** | 表达业务概念和规则 | 映射数据库表结构 |
| **注解** | 无框架注解 | 有 @Table、@Id 等 |
| **字段** | 业务需要的字段 | 数据库表的字段 |
| **生命周期** | 跟随业务流程 | 跟随数据库操作 |

```java
// Domain 层的 Entity：纯业务
public class User {
    private Long id;
    private String username;
    private String password;
    private UserStatus status;  // 枚举

    public void activate() { ... }  // 业务方法
}

// Infrastructure 层的 PO：映射数据库
@Table("t_user")
public class UserPO {
    @Id(keyType = KeyType.Auto)
    private Long id;

    @Column("user_name")
    private String username;

    private String password;

    private String status;  // 字符串，对应数据库 varchar

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;  // 逻辑删除
}
```

**为什么要分开？**

1. **解耦**：数据库表结构变化不影响业务逻辑
2. **灵活**：Entity 可以组合多个 PO 的数据
3. **纯净**：Domain 层不依赖 ORM 框架

## 常见问题 FAQ

### Q1: Service 层去哪了？

DDD 中的 Service 拆成了两种：
- **ApplicationService**（应用层）：编排、协调
- **DomainService**（领域层）：业务规则

### Q2: DAO 层去哪了？

DAO 演变成了：
- **Repository 接口**（领域层）：定义仓储契约
- **RepositoryImpl**（基础设施层）：实现仓储，内部可能包含 Mapper

### Q3: 小项目需要用 DDD 吗？

不一定。DDD 适合：
- 业务复杂度高的项目
- 需要长期维护的项目
- 团队规模较大的项目

简单的 CRUD 系统用三层架构足够了。

### Q4: DDD 会不会增加代码量？

确实会增加一些，主要是：
- Entity ↔ PO 转换
- 更多的接口定义

但换来的是：
- 更清晰的代码结构
- 更容易测试
- 更容易维护
- 更容易扩展

### Q5: 领域事件和 MQ 消息有什么区别？

- **领域事件**：领域内部的事件，表示「发生了什么」
- **MQ 消息**：技术实现，是领域事件的一种传递方式

领域事件可以通过多种方式传递：
- 进程内直接调用
- Spring Event
- MQ（Kafka、RabbitMQ）

---

# Part 2: 项目实战

以下是本项目的具体实现说明。

## 技术栈

- Java 17
- Spring Boot 2.7.x
- MyBatis-Flex
- Lettuce (Redis)
- gRPC
- JWT 认证

## 功能特性

- ✅ Swagger 文档：http://localhost:10086/doc.html
- ✅ 数据库支持（Redis、MySQL）
- ✅ 全局 TraceId 链路追踪
- ✅ JWT 鉴权
- ✅ 全局 API 返回值包装
- ✅ 全局异常处理
- ✅ 方法执行耗时注解
- ✅ 分布式锁工具类 & 注解
- ✅ 全局方法执行耗时 & 异常监控

## Maven 多模块结构

```
fly/
├── pom.xml                      # 父 POM（依赖管理）
├── fly-domain/                  # 领域层（最纯净，无外部依赖）
├── fly-application/             # 应用层（业务编排）
├── fly-infrastructure/          # 基础设施层（技术实现）
├── fly-interfaces/              # 接口层（对外入口）
└── fly-starter/                 # 启动模块（Spring Boot 入口）
```

### 模块依赖关系

```
fly-starter
     │
     ▼
fly-interfaces ──────► fly-application ──────► fly-domain
                              │                    ▲
                              ▼                    │
                       fly-infrastructure ─────────┘
```

**依赖规则（编译期强制）**：
- `fly-domain`：无依赖，最纯净
- `fly-application`：依赖 `fly-domain`
- `fly-infrastructure`：依赖 `fly-domain`（实现其接口）
- `fly-interfaces`：依赖 `fly-application` + `fly-infrastructure`
- `fly-starter`：依赖 `fly-interfaces`（传递依赖所有模块）

### 为什么用多模块？

| 优势 | 说明 |
|------|------|
| **依赖强制隔离** | 编译期阻止违规依赖，domain 层不可能引入 infrastructure |
| **职责清晰** | 每个模块有明确的职责边界 |
| **独立编译** | 只编译修改的模块，加快构建速度 |
| **可复用** | 可以单独引用 `fly-domain` 供其他服务使用 |

## 各层职责

```
┌─────────────────────────────────────────────────────────────┐
│                   fly-interfaces（接口层）                    │
│  职责：接收外部请求，参数校验，调用应用层                           │
│  包含：Controller、RPC Service、MQ Consumer                    │
├─────────────────────────────────────────────────────────────┤
│                   fly-application（应用层）                    │
│  职责：业务编排、事务控制、领域服务协调、DTO 转换                    │
│  包含：ApplicationService、Assembler、DTO                      │
├─────────────────────────────────────────────────────────────┤
│                     fly-domain（领域层）                       │
│  职责：核心业务规则、领域逻辑、业务约束                             │
│  包含：Entity、DomainService、Repository(接口)、Event           │
├─────────────────────────────────────────────────────────────┤
│                 fly-infrastructure（基础设施层）                │
│  职责：技术实现、外部服务集成、持久化                               │
│  包含：RepositoryImpl、Mapper、PO、Cache、MQ、Redis、Auth        │
└─────────────────────────────────────────────────────────────┘
```

## 详细目录结构

### fly-domain（领域层）

```
fly-domain/src/main/java/com/bird/fly/domain/
├── common/
│   ├── error/DomainErrors.java          # 领域错误码
│   └── exception/DomainException.java   # 领域异常
└── user/
    ├── entity/User.java                 # 领域实体（纯 POJO）
    ├── enums/UserStatus.java            # 枚举
    ├── event/
    │   ├── UserRegisteredEvent.java     # 领域事件
    │   └── UserEventPublisher.java      # 事件发布接口
    ├── repository/UserRepository.java   # 仓储接口
    └── service/UserDomainService.java   # 领域服务
```

**关键设计**：
- `User` 实体是纯 POJO，不包含任何框架注解（如 `@Table`）
- `UserRepository` 是接口，由 infrastructure 层实现
- `UserEventPublisher` 是接口，由 infrastructure 层实现

### fly-application（应用层）

```
fly-application/src/main/java/com/bird/fly/application/
└── user/
    ├── UserApplicationService.java      # 应用服务
    ├── assembler/UserAssembler.java     # 对象转换器
    └── dto/
        ├── request/UserRegisterRequest.java
        └── response/UserVO.java
```

**关键设计**：
- DTO 定义在 application 层，供 interfaces 层使用
- Assembler 负责 DTO ↔ Entity 转换
- 事务控制在这一层（`@Transactional`）

### fly-infrastructure（基础设施层）

```
fly-infrastructure/src/main/java/com/bird/fly/infrastructure/
├── persistence/user/
│   ├── UserMapper.java                  # MyBatis Mapper
│   ├── UserRepositoryImpl.java          # 仓储实现
│   ├── po/UserPO.java                   # 持久化对象（带 @Table）
│   └── cache/UserCache.java             # 缓存
├── mq/producer/UserEventProducer.java   # MQ 生产者（实现 UserEventPublisher）
├── auth/                                # 认证模块
├── web/                                 # Web 配置
├── redis/                               # Redis 模块
└── common/                              # 通用组件
    ├── annotation/                      # 注解
    ├── aspect/                          # 切面
    ├── error/                           # 错误码
    ├── exception/                       # 异常
    └── util/                            # 工具类
```

**关键设计**：
- `UserPO` 是持久化对象，包含 `@Table`、`@Id` 等数据库注解
- `UserRepositoryImpl` 实现 domain 层的 `UserRepository` 接口
- `UserEventProducer` 实现 domain 层的 `UserEventPublisher` 接口
- 包含 PO ↔ Entity 的转换逻辑

### fly-interfaces（接口层）

```
fly-interfaces/src/main/java/com/bird/fly/interfaces/
├── api/user/UserController.java         # HTTP API
├── rpc/user/
│   ├── UserRpcService.java              # RPC 接口
│   └── UserRpcServiceImpl.java          # RPC 实现
└── mq/consumer/UserEventConsumer.java   # MQ 消费者
```

### fly-starter（启动模块）

```
fly-starter/
├── src/main/java/com/bird/fly/
│   └── FlyApplication.java              # Spring Boot 启动类
└── src/main/resources/
    ├── application.yml                  # 配置文件
    └── logback-spring.xml               # 日志配置
```

## 依赖倒置原则（DIP）

本项目严格遵循依赖倒置原则：

```
┌─────────────┐      定义接口      ┌─────────────────┐
│   domain    │ ◄──────────────── │  infrastructure │
│             │                   │                 │
│ UserRepository (interface)      │ UserRepositoryImpl
│ UserEventPublisher (interface)  │ UserEventProducer
└─────────────┘                   └─────────────────┘
        ▲                                 │
        │                                 │
        └─────────── 实现接口 ─────────────┘
```

**运行时**：Spring 自动将 `UserRepositoryImpl` 注入到 `UserDomainService` 中。

## 调用链路

```
HTTP Request
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ fly-interfaces                                               │
│    UserController                                           │
│         │                                                   │
│         │ UserRegisterRequest (from fly-application)        │
│         ▼                                                   │
├─────────────────────────────────────────────────────────────┤
│ fly-application                                              │
│    UserApplicationService                                   │
│         │                                                   │
│         │ UserAssembler.toEntity()                          │
│         ▼                                                   │
│    ┌────────────┐                                           │
│    │   User     │ (Entity from fly-domain)                  │
│    └────────────┘                                           │
│         │                                                   │
│         ▼                                                   │
├─────────────────────────────────────────────────────────────┤
│ fly-domain                                                   │
│    UserDomainService                                        │
│         │                                                   │
│         │ UserRepository.save() (interface)                 │
│         ▼                                                   │
├─────────────────────────────────────────────────────────────┤
│ fly-infrastructure                                           │
│    UserRepositoryImpl                                       │
│         │                                                   │
│         │ toPO() → UserMapper.insert() → toEntity()         │
│         ▼                                                   │
│    ┌────────────┐                                           │
│    │  UserPO    │ (Persistent Object)                       │
│    └────────────┘                                           │
│         │                                                   │
│         ▼                                                   │
│      MySQL                                                  │
└─────────────────────────────────────────────────────────────┘
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Redis（可选，用于分布式锁和缓存）

### 配置

```yaml
# fly-starter/src/main/resources/application.yml
redis:
  cluster:
    host: localhost
    port: 6379
    timeout: 10
    database: 0

jwt:
  header: Authorization
  token-prefix: Bearer
  secret: your-secret-key
  expire-time: 86400
```

### 编译运行

```bash
# 设置 JAVA_HOME（如有多版本）
export JAVA_HOME=/path/to/jdk17

# 编译所有模块
mvn clean compile

# 运行测试
mvn test

# 启动应用（在 fly-starter 模块）
cd fly-starter
mvn spring-boot:run

# 或者从根目录启动
mvn spring-boot:run -pl fly-starter
```

### API 文档

启动后访问：http://localhost:10001/doc.html

## 内置功能

### 注解

| 注解 | 说明 |
|------|------|
| `@LoginRequired` | 需要登录才能访问 |
| `@UserId` | 自动注入当前登录用户 ID |
| `@DistributedLock` | 分布式锁 |
| `@TimeWatcher` | 方法耗时监控 |
| `@Traceable` | 链路追踪 |

### 使用示例

```java
@GetMapping("/profile")
@LoginRequired
public UserVO getProfile(@UserId Long userId) {
    return userApplicationService.getById(userId);
}

@PostMapping("/order")
@DistributedLock(prefix = "order")
public void createOrder(@LockKey Long userId) {
    // 自动加分布式锁，key = "order:${userId}"
}
```

## 新增业务模块指南

以新增 `Order` 模块为例：

### 1. fly-domain

```java
// 领域实体
domain/order/entity/Order.java

// 仓储接口
domain/order/repository/OrderRepository.java

// 领域服务
domain/order/service/OrderDomainService.java

// 领域事件
domain/order/event/OrderCreatedEvent.java
domain/order/event/OrderEventPublisher.java
```

### 2. fly-application

```java
// 应用服务
application/order/OrderApplicationService.java

// DTO
application/order/dto/request/CreateOrderRequest.java
application/order/dto/response/OrderVO.java

// 转换器
application/order/assembler/OrderAssembler.java
```

### 3. fly-infrastructure

```java
// 持久化对象
infrastructure/persistence/order/po/OrderPO.java

// Mapper
infrastructure/persistence/order/OrderMapper.java

// 仓储实现
infrastructure/persistence/order/OrderRepositoryImpl.java

// 事件发布实现
infrastructure/mq/producer/OrderEventProducer.java
```

### 4. fly-interfaces

```java
// Controller
interfaces/api/order/OrderController.java
```

## Git 技巧

### 停止追踪文件

如果 logs 文件夹已经被 git 跟踪，需要先停止跟踪：

```bash
git rm --cached -r logs/
```

然后在 `.gitignore` 中添加规则。

## License

MIT
