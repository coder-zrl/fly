# 项目文档

本目录包含项目的技术文档、UML 图和 SQL 脚本。

## 目录结构

```
docs/
├── README.md                            # 本文件
├── uml/                                 # UML 图（PlantUML 格式）
│   ├── ddd-architecture-overview.puml  # DDD 架构总览图
│   ├── user-domain-class.puml          # 用户领域类图
│   ├── user-register-sequence.puml     # 用户注册时序图
│   └── user-login-sequence.puml        # 用户登录时序图
└── sql/                                 # SQL 建表脚本（按领域划分）
    └── user.sql                        # 用户领域表结构
```

---

## UML 图

### 命名规范

```
{领域}-{图类型}.puml
```

| 图类型 | 后缀 | 示例 |
|--------|------|------|
| 类图 | `-class` | `user-domain-class.puml` |
| 时序图 | `-sequence` | `user-register-sequence.puml` |
| 活动图 | `-activity` | `order-checkout-activity.puml` |
| 状态图 | `-state` | `order-state.puml` |
| 架构图 | `-architecture` | `ddd-architecture-overview.puml` |

### 查看方式

1. **IDE 插件**：IntelliJ 安装 "PlantUML Integration"，VS Code 安装 "PlantUML"
2. **在线预览**：复制内容到 [PlantUML Server](http://www.plantuml.com/plantuml/uml/)
3. **命令行生成图片**：
   ```bash
   # 安装（Mac）
   brew install plantuml

   # 生成 PNG
   plantuml docs/uml/*.puml

   # 生成 SVG
   plantuml -tsvg docs/uml/*.puml
   ```

### 文件列表

| 文件 | 类型 | 描述 |
|------|------|------|
| `ddd-architecture-overview.puml` | 架构图 | DDD 四层架构总览 |
| `user-domain-class.puml` | 类图 | 用户领域各层类结构 |
| `user-register-sequence.puml` | 时序图 | 用户注册流程 |
| `user-login-sequence.puml` | 时序图 | 用户登录流程 |

### 新增 UML 图

1. 在 `docs/uml/` 下创建 `.puml` 文件
2. 按命名规范命名：`{领域}-{图类型}.puml`
3. 文件开头添加注释说明图的用途

---

## SQL 脚本

### 命名规范

```
{领域名}.sql
```

- 按领域划分，一个领域一个文件
- 文件名使用小写，多个单词用下划线连接
- 每个文件包含该领域的**所有**表结构

示例：
- `user.sql` - 用户领域
- `order.sql` - 订单领域
- `payment.sql` - 支付领域

### 表命名规范

| 规则 | 示例 |
|------|------|
| 统一前缀 `t_` | `t_user`, `t_order` |
| 小写 + 下划线 | `t_user_login_log` |
| 领域名 + 实体名 | `t_order_item` |

### 字段命名规范

| 规则 | 示例 |
|------|------|
| 小写 + 下划线 | `user_id`, `created_at` |
| 主键统一用 `id` | `id BIGINT AUTO_INCREMENT` |
| 时间字段用 `_at` 后缀 | `created_at`, `updated_at` |
| 布尔字段用形容词/动词 | `deleted`, `enabled`, `is_active` |
| 状态字段用 `status` | `status VARCHAR(20)` |

### 索引命名规范

| 类型 | 前缀 | 示例 |
|------|------|------|
| 主键 | `pk_` | `PRIMARY KEY (id)` |
| 唯一索引 | `uk_` | `UNIQUE KEY uk_username (username)` |
| 普通索引 | `idx_` | `KEY idx_created_at (created_at)` |
| 联合索引 | `idx_` | `KEY idx_user_status (user_id, status)` |

### SQL 文件模板

```sql
-- ============================================
-- {领域名}领域 - 数据库表结构
-- ============================================

-- {表描述}
DROP TABLE IF EXISTS `t_xxx`;
CREATE TABLE `t_xxx` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    -- 业务字段...
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    PRIMARY KEY (`id`),
    -- 索引...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='{表描述}';
```

### 文件列表

| 文件 | 领域 | 包含的表 |
|------|------|----------|
| `user.sql` | 用户领域 | t_user, t_user_login_log |

### 执行方式

```bash
mysql -u root -p your_database < docs/sql/user.sql
```

### 新增 SQL 脚本

1. 在 `docs/sql/` 下创建 `{领域名}.sql` 文件
2. 按模板编写建表语句
3. 遵循命名规范
4. 更新本 README 的文件列表
