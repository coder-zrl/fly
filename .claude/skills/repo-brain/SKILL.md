---
name: repo-brain
description: Use when initializing a DDD repository knowledge base, setting up docs folder structure for a new project, or when user asks to create documentation scaffolding for progressive disclosure
---

# Repo Brain - 仓库知识库初始化

## Overview

为 DDD 仓库初始化标准化的 docs 知识库目录结构，支持渐进式信息披露，帮助 AI 理解代码库。

**核心原则：** 仅初始化目录骨架和模板文件，不遍历代码生成具体功能文档。

## When to Use

- 新项目需要建立文档知识库
- 用户说"初始化 docs"、"创建知识库"、"repo brain"
- 仓库缺少标准化的 docs 目录结构

**When NOT to use:**
- 已有完整 docs 结构的项目
- 用户只是想添加单个文档
- 需要为具体功能编写详细文档（那是手动工作）

## Quick Reference

| 目录 | 职责                    |
|------|-----------------------|
| `00_brainstorming/` | 需求讨论、初步构思、临时方案设计、执行计划 |
| `01_index/` | 全局索引（只放链接）            |
| `02_domains/` | 领域知识（正文主战场）           |
| `03_infrastructure/` | 基础设施（Sa-Token、分布式锁等）  |
| `04_dependencies/` | 外部依赖文档                |
| `05_templates/` | 文档模板（技术方案模板等）         |

## Implementation

### Step 1: 创建目录结构

```bash
# 在项目根目录执行
mkdir -p docs/{00_brainstorming,01_index,02_domains,03_infrastructure,04_dependencies,05_templates}
```

### Step 2: 创建根目录 CLAUDE.md

在**项目根目录**创建 `CLAUDE.md`（不是 docs 目录下），添加 docs 知识库说明：

```markdown
# CLAUDE.md

> 本文档帮助 AI 理解项目结构和文档知识库。

## 文档知识库

详细文档位于 `docs/` 目录，按以下结构组织：

| 目录 | 职责 | 放什么 |
|------|------|--------|
| `docs/00_brainstorming/` | 需求讨论 | 想法、讨论记录、初步构思、临时方案设计、执行计划 |
| `docs/01_index/` | 全局索引 | 链接清单（指向各领域） |
| `docs/02_domains/` | 领域知识 | 领域概览、功能、接口、事件、数据模型 |
| `docs/03_infrastructure/` | 基础设施 | Sa-Token、分布式锁等可复用能力 |
| `docs/04_dependencies/` | 外部依赖 | 第三方服务接入文档 |
| `docs/05_templates/` | 文档模板 | 技术方案模板等 |

**重要**：与 AI 讨论得到的方案设计、执行计划等临时文档，统一放在 `docs/00_brainstorming/` 目录下，不要放在 `plans/` 或其他目录。

## 查文档顺序

```
docs/01_index/README.md → docs/02_domains/<domain>/01_领域概览.md → features/001-xxx/01_功能概述.md → 02_技术方案.md → 代码
```

## 快速定位

| 我想... | 去哪找 |
|---------|--------|
| 找某个业务领域 | `docs/02_domains/<domain>/01_领域概览.md` |
| 找某个功能 | `docs/02_domains/<domain>/features/001-xxx/01_功能概述.md` |
| 找 HTTP/RPC 接口 | `docs/02_domains/<domain>/interfaces/api.md` |
| 找领域事件 | `docs/02_domains/<domain>/interfaces/events.md` |
| 找数据库表/Redis | `docs/02_domains/<domain>/data_model/` |
| 找基础设施 | `docs/03_infrastructure/` |
| 找外部依赖 | `docs/04_dependencies/` |
| 找与AI讨论记录/方案设计/执行计划 | `docs/00_brainstorming/` |
| 找文档模板 | `docs/05_templates/` |

## 新建文档

### 新建领域
```
docs/02_domains/<domain>/
├── 01_领域概览.md    # 必须：边界、术语、不变量、功能列表、快速入口
├── interfaces/       # 必须：接口和事件正文
│   ├── api.md
│   └── events.md
├── data_model/       # 可选：有表才建
└── features/         # 必须
```

### 新建功能
```
docs/02_domains/<domain>/features/001-功能名/
├── 01_功能概述.md    # 必须：功能入口，背景目标、关联链接
├── 02_技术方案.md    # 必须：流程、代码入口、异常处理
├── uml/              # 可选：时序图等
└── archived/         # 可选：历史版本
```

## 唯一正文原则（避免双写）

| 内容类型 | 正文位置 | 索引位置（只放链接） |
|----------|----------|----------------------|
| HTTP/RPC 接口 | `docs/02_domains/<domain>/interfaces/api.md` | `docs/01_index/01_HTTP-RPC接口索引.md` |
| 领域事件 | `docs/02_domains/<domain>/interfaces/events.md` | `docs/01_index/02_领域事件索引.md` |
| 数据库表 | `docs/02_domains/<domain>/data_model/数据库表.md` | — |

## 文件命名规则

| 类型 | 规则 | 示例 |
|------|------|------|
| 一级目录 | `00_`、`01_`... 编号 | `00_brainstorming/`、`01_index/` |
| 子文件夹 | 不编号 | `data_model/`、`features/`、`interfaces/` |
| 功能目录 | `001-`、`002-`... 编号 | `001-用户注册/`、`002-用户登录/` |
| 入口文件 | 01_领域概览.md / 01_功能概述.md | 各目录的入口 |
| 其他文件 | 中文命名 | `02_技术方案.md`、`接口.md` |

## 文档变更规则

| 变更类型 | 更新哪里 |
|----------|----------|
| 新增/修改 HTTP API | `docs/02_domains/<domain>/interfaces/api.md` |
| 新增/修改领域事件 | `docs/02_domains/<domain>/interfaces/events.md` |
| 新增/修改数据库表 | `docs/02_domains/<domain>/data_model/数据库表.md` |
| 功能重大变更 | `archived/` 归档旧版本，更新 `02_技术方案.md` |
| 领域规则变更 | `01_领域概览.md` |
| 新增领域 | `docs/01_index/` 添加链接 |
```

### Step 3: 创建各目录 README

**00_brainstorming/README.md:**
```markdown
# Brainstorming（头脑风暴）

> 此目录用于存放与 AI 交流时的想法、讨论记录、方案设计、执行计划等。

---

## 产出物

每次脑暴通常产出两个文件：

| 文件类型 | 说明 | 命名示例 |
|---------|------|---------|
| **设计文档** | 完整的技术方案，包含功能范围、API 设计、代码结构、核心逻辑、数据模型等 | `2026-02-25-用户登录-设计.md` |
| **执行计划** | AI 后续要执行的任务清单，按 Task 拆分，每个 Task 包含具体步骤和验证方式 | `2026-02-25-用户登录-执行计划.md` |

## 流程

```
想法/需求 → 脑暴讨论 → 设计文档 → 执行计划 → 代码实现
                ↓
        docs/00_brainstorming/
```

当功能完成后，设计文档可归档或迁移到 `docs/02_domains/<domain>/features/` 中作为正式技术文档。

## 文件命名

- 格式：`YYYY-MM-DD-主题-类型.md`
- 类型：`设计` 或 `执行计划`
- 示例：
  - `2026-02-25-用户登录-设计.md`
  - `2026-02-25-用户登录-执行计划.md`
```

**01_index/README.md:**
```markdown
# 索引

> 全局索引入口，只放链接清单，正文在各领域目录中。

---

## 领域入口

| 领域 | 说明 | 链接 |
|------|------|------|
| （待添加） | — | — |

---

## 索引列表

| 类型 | 链接 | 说明 |
|------|------|------|
| HTTP/RPC 接口 | [01_HTTP-RPC接口索引.md](./01_HTTP-RPC接口索引.md) | 各领域接口汇总 |
| 领域事件 | [02_领域事件索引.md](./02_领域事件索引.md) | 各领域事件汇总 |
| 外部依赖 | [03_外部依赖索引.md](./03_外部依赖索引.md) | 第三方服务依赖 |
```

**01_index/01_HTTP-RPC接口索引.md:**
```markdown
# HTTP/RPC 接口索引

> 只放链接，正文在各领域的 `interfaces/api.md` 中。

---

## 按领域

| 领域 | 链接 |
|------|------|
| （待添加） | — |
```

**01_index/02_领域事件索引.md:**
```markdown
# 领域事件索引

> 只放链接，正文在各领域的 `interfaces/events.md` 中。

---

## 按领域

| 领域 | 链接 |
|------|------|
| （待添加） | — |
```

**01_index/03_外部依赖索引.md:**
```markdown
# 外部依赖索引

> 只放链接，详情在 `04_dependencies/` 中。

---

## 依赖列表

| 依赖 | 说明 | 链接 |
|------|------|------|
| （待添加） | — | — |
```

**02_domains/README.md:**
```markdown
# 领域

> 本目录按业务领域组织文档，每个子目录对应一个限界上下文（Bounded Context）。

## 领域列表

| 领域 | 说明 | 链接 |
|------|------|------|
| （待添加） | — | — |

## 目录结构

每个领域目录的标准结构：

```
<domain>/
├── 01_领域概览.md     # 领域入口：边界、术语、不变量、功能列表、快速入口
├── interfaces/        # 接口和事件正文（唯一位置）
│   ├── api.md
│   └── events.md
├── data_model/        # 数据模型
│   ├── 数据库表.md
│   └── Redis键.md
└── features/          # 功能列表
    └── 001-功能名/
        ├── 01_功能概述.md    # 功能入口
        ├── 02_技术方案.md
        ├── uml/
        └── archived/
```
```

**03_infrastructure/README.md:**
```markdown
# Infrastructure（基础设施）

> 目的：快速找到"系统已有能力/积木"及其入口与用法，避免重复造轮子。

## 认证与安全

（待添加）

## 基础设施

（待添加）

## Web 通用

（待添加）

## 工具类

（待添加）
```

**04_dependencies/README.md:**
```markdown
# 外部依赖

> 本目录介绍项目依赖的外部服务、第三方 API 等。

## 依赖列表

（暂无外部依赖）

## 目录结构

每个外部依赖一个文件，包含：
- 服务名称与用途
- 接入方式（SDK/HTTP/RPC）
- 配置说明
- 调用示例
- 相关文档链接
```

**05_templates/README.md:**
```markdown
# Templates（模板）

> 此目录存放各类文档模板，方便快速创建规范化的文档。

## 模板列表

| 模板 | 用途 | 使用场景 |
|------|------|---------|
| [01_技术方案模板.md](./01_技术方案模板.md) | 功能设计文档 | 新功能开发前的方案设计 |

## 使用方式

1. 复制对应模板到目标目录
2. 按模板说明填写内容
3. 删除模板中的使用说明

### 示例

```bash
# 复制技术方案模板
cp docs/05_templates/01_技术方案模板.md docs/00_brainstorming/2026-03-01-订单支付-设计.md
```
```

### Step 4: 创建技术方案模板

**05_templates/01_技术方案模板.md:**

参考 `docs/05_templates/01_技术方案模板.md` 的完整内容，包含以下章节：
1. 背景与目标
2. 涉及领域
3. 数据模型变更（数据库表、Redis）
4. 接口设计（HTTP、错误码）
5. 流程设计（UML 时序图、活动图）
6. 代码结构（新增/修改文件、调用链路）
7. 安全考虑
8. 测试用例
9. 上线计划
10. 参考资料

### Step 5: 完整目录结构

初始化完成后的目录结构：

```
project-root/
├── CLAUDE.md                              # AI 使用指南（根目录）
├── docs/
│   ├── 00_brainstorming/
│   │   └── README.md
│   ├── 01_index/
│   │   ├── README.md
│   │   ├── 01_HTTP-RPC接口索引.md
│   │   ├── 02_领域事件索引.md
│   │   └── 03_外部依赖索引.md
│   ├── 02_domains/
│   │   └── README.md
│   ├── 03_infrastructure/
│   │   └── README.md
│   ├── 04_dependencies/
│   │   └── README.md
│   └── 05_templates/
│       ├── README.md
│       └── 01_技术方案模板.md
└── ...
```

## Common Mistakes

| 错误 | 正确做法 |
|------|----------|
| 初始化时遍历代码生成所有功能文档 | 仅创建目录骨架，具体文档按需添加 |
| 在 01_index 写正文内容 | 01_index 只放链接，正文在 02_domains |
| 功能目录不编号 | 使用 001-、002- 编号 |
| 子文件夹加编号 | data_model/、features/ 等不编号 |
| CLAUDE.md 放在 docs 下 | CLAUDE.md 放在项目根目录 |
| 方案设计/执行计划放在 plans/ | 统一放在 00_brainstorming/ |

## Checklist

- [ ] 创建 docs/ 下 6 个一级目录（含 05_templates）
- [ ] 创建根目录 CLAUDE.md（不是 docs/CLAUDE.md）
- [ ] 创建各目录 README.md
- [ ] 创建 01_index 下的索引文件
- [ ] 创建 05_templates/01_技术方案模板.md