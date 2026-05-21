<div align="center">

# AI 智慧学生管理系统

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green?style=flat-square&logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.1-blue?style=flat-square&logo=spring)
![Vue](https://img.shields.io/badge/Vue-3.4-brightgreen?style=flat-square&logo=vue.js)
![Naive UI](https://img.shields.io/badge/Naive%20UI-2.38-blue?style=flat-square)
![License](https://img.shields.io/badge/License-Apache%202.0-yellow?style=flat-square)

**基于 Spring Cloud Alibaba + Vue 3 + LangChain4j 的企业级 AI 智慧学生管理平台**

</div>

---

## 项目简介

AI 智慧学生管理系统是一个基于微服务架构的现代化教育管理平台，采用前后端分离设计，提供完整的学生、教师、班级、课程、成绩管理功能。系统深度集成 LangChain4j AI 框架，支持 DeepSeek / OpenAI / Ollama 多种大模型，提供智能问答、成绩预测、评语生成、风险预警、学习分析、智能排课等六大 AI 能力。项目采用企业级技术栈，适合学习和二次开发。

## 功能特性

### 核心业务
- **学生管理** - 学生信息增删改查、分页查询、导入导出
- **教师管理** - 教师信息增删改查、分页查询
- **班级管理** - 班级信息增删改查、班主任/班长配置、人数统计
- **课程管理** - 课程信息增删改查、课程分类、排课信息
- **成绩管理** - 平时/期中/期末成绩录入、总评计算、绩点/等级/排名
- **数据仪表盘** - ECharts 统计图表、数据大屏、工作台概览
- **公告管理** - 系统公告发布与管理
- **消息通知** - 内部消息推送
- **文件管理** - MinIO 对象存储、文件上传下载
- **操作日志** - 系统操作审计日志

### AI 智能助手
- **智能问答** - 基于 LangChain4j + DeepSeek/OpenAI/Ollama 的校园知识问答，支持 RAG 知识库检索
- **成绩预测** - 基于多维历史数据预测成绩和挂科风险
- **评语生成** - 自动生成班主任评语、学期总结评语
- **风险预警** - 实时检测成绩波动、出勤异常、挂科风险
- **学习分析** - 个人学习画像、知识点掌握度分析
- **智能排课** - 智能排课算法、课表优化建议

### 权限控制
- **RBAC 权限模型** - 基于角色的细粒度权限控制，权限标识格式 `module:action`
- **Sa-Token 认证** - JWT 风格无状态认证，Redis 会话存储
- **三层权限** - 目录（一级菜单）/ 菜单（二级页面）/ 按钮（操作按钮）
- **三级角色** - 超级管理员（全部权限）、教师（教学管理权限）、学生（查看权限）

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 微服务基础框架 |
| Spring Cloud | 2023.0.1 | 微服务治理 |
| Spring Cloud Alibaba | 2023.0.1.0 | Alibaba 微服务套件 |
| Spring Cloud Gateway | - | API 网关 |
| Nacos | 2.3.1 | 注册中心 / 配置中心 |
| Sentinel | - | 服务熔断降级 |
| MyBatis-Flex | 1.9.3 | ORM 框架 |
| MySQL | 8.0 | 数据库 |
| Redis | 7.0+ | 缓存 |
| Redisson | 3.30.0 | Redis 客户端 |
| RabbitMQ | 3.12 | 消息队列 |
| Sa-Token | 1.38.0 | 认证授权 |
| Knife4j | 4.5.0 | API 文档 |
| LangChain4j | 0.33.0 | AI 大模型集成 |
| MinIO | 8.5.10 | 对象存储 |
| EasyExcel | 3.3.4 | Excel 导入导出 |
| MapStruct | 1.5.5 | 对象转换 |
| Hutool | 5.8.28 | Java 工具库 |
| Druid | 1.2.22 | 数据库连接池 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.21 | 前端框架 |
| TypeScript | 5.4.3 | 类型安全 |
| Vite | 5.2.8 | 构建工具 |
| Naive UI | 2.38.2 | UI 组件库 |
| Pinia | 2.1.7 | 状态管理 |
| Vue Router | 4.3.0 | 路由管理 |
| Axios | 1.6.8 | HTTP 客户端 |
| ECharts | 5.5.0 | 图表库 |
| UnoCSS | 0.58.5 | 原子化 CSS |
| Dayjs | 1.11.10 | 日期处理 |

## 项目结构

```
student-management-system/
├── gateway-service/                   # API 网关 (端口 8080)
├── auth-service/                      # 认证授权服务 (端口 8081)
├── user-service/                      # 用户管理服务 (端口 8082)
├── course-service/                    # 课程管理服务 (端口 8083)
├── score-service/                     # 成绩管理服务 (端口 8084)
├── class-service/                     # 班级管理服务 (端口 8085)
├── ai-service/                        # AI 智能服务 (端口 8086)
│   ├── src/main/java/com/student/ai/
│   │   ├── controller/                # REST 控制器
│   │   ├── service/                   # 业务接口
│   │   │   ├── impl/                  # 服务实现
│   │   │   ├── agent/                 # AI Agent
│   │   │   └── rag/                   # RAG 知识检索
│   │   ├── dto/                       # 数据传输对象
│   │   ├── vo/                        # 视图对象
│   │   ├── entity/                    # 数据实体
│   │   └── mapper/                    # MyBatis-Flex Mapper
│   └── src/main/resources/
├── file-service/                      # 文件存储服务 (端口 8087)
├── message-service/                   # 消息通知服务 (端口 8088)
├── monitor-service/                   # 服务监控 (端口 8089)
├── student-common/                    # 公共模块
│   ├── student-common-core/           # 核心基础 (Result、异常、常量)
│   ├── student-common-security/       # 安全认证 (Sa-Token 集成)
│   ├── student-common-mybatis/        # MyBatis-Flex 公共配置
│   ├── student-common-redis/          # Redis/Redisson 配置
│   ├── student-common-mq/             # RabbitMQ 配置
│   └── student-common-ai/             # AI 公共配置 (LangChain4j 模型)
├── student-admin-web/                 # Vue 3 前端
│   ├── src/
│   │   ├── api/                       # API 请求封装
│   │   ├── layouts/                   # 布局组件 (AdminLayout)
│   │   ├── router/                    # 路由配置
│   │   ├── store/                     # Pinia 状态管理
│   │   ├── views/                     # 页面视图
│   │   │   ├── login/                 # 登录页
│   │   │   ├── dashboard/             # 工作台 + 数据大屏
│   │   │   ├── student/               # 学生管理
│   │   │   ├── teacher/               # 教师管理
│   │   │   ├── class/                 # 班级管理
│   │   │   ├── course/                # 课程管理
│   │   │   ├── score/                 # 成绩管理
│   │   │   ├── ai/                    # AI 智能中心
│   │   │   ├── notice/                # 公告管理
│   │   │   ├── message/               # 消息通知
│   │   │   ├── file/                  # 文件管理
│   │   │   ├── profile/               # 个人中心
│   │   │   └── system/                # 系统设置
│   │   ├── utils/                     # 工具函数
│   │   └── types/                     # TypeScript 类型定义
│   └── package.json
├── sql/                               # 数据库脚本
│   ├── init.sql                       # 建库建表 + 默认数据
│   ├── test_data.sql                  # 测试数据
│   └── ai_knowledge_base.sql          # AI 知识库数据
├── docker/                            # Docker 部署
│   ├── docker-compose.yml
│   └── prometheus.yml
├── k8s/                               # Kubernetes 部署
│   └── deployment.yaml
└── docs/                              # 文档
    └── nacos/                         # Nacos 配置示例
```

## 快速开始

### 环境要求

- JDK 21+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- RabbitMQ 3.12+ (可选)
- Nacos 2.3.1+ (可选)
- MinIO (可选)
- Ollama (可选，本地 AI)

### 数据库初始化

```bash
# 创建数据库并导入初始数据
mysql -u root -p < sql/init.sql

# 导入测试数据（可选）
mysql -u root -p < sql/test_data.sql

# 导入 AI 知识库（可选）
mysql -u root -p < sql/ai_knowledge_base.sql
```

### 使用 Docker Compose 启动中间件

```bash
docker-compose -f docker/docker-compose.yml up -d mysql redis nacos rabbitmq minio
```

### 后端启动

```bash
# 编译全部模块
mvn clean install -DskipTests -T 4

# 启动网关和核心服务
mvn spring-boot:run -pl gateway-service,auth-service,user-service,course-service,score-service,class-service,ai-service
```

或者使用 IDE 逐个启动各服务。

后端启动后访问 API 文档：http://localhost:8080/doc.html

### 前端启动

```bash
cd student-admin-web

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端访问：http://localhost:5173

### 默认账号

所有测试账号密码统一为：**123456**

| 账号 | 密码 | 姓名 | 角色 | 说明 |
|------|------|------|------|------|
| admin | 123456 | 系统管理员 | 超级管理员 | 所有权限 |
| zhangsan | 123456 | 张三 | 教师 | 教学管理（增改） |
| stu_zs | 123456 | 张三丰 | 学生 | 查看权限 |

## 服务架构

### 微服务总览

| 服务 | 端口 | 说明 |
|------|------|------|
| gateway-service | 8080 | API 网关，统一路由转发 |
| auth-service | 8081 | 认证授权，登录/Token/权限 |
| user-service | 8082 | 用户管理，学生/教师/公告/日志/仪表盘 |
| course-service | 8083 | 课程管理，CRUD + 分类 |
| score-service | 8084 | 成绩管理，CRUD + 绩点计算 |
| class-service | 8085 | 班级管理，CRUD + 人数统计 |
| ai-service | 8086 | AI 智能，六大 AI 功能 |
| file-service | 8087 | 文件存储，MinIO 集成 |
| message-service | 8088 | 消息通知，RabbitMQ 推送 |
| monitor-service | 8089 | 服务监控，Actuator + Prometheus |

### 网关路由

| 路由前缀 | 目标服务 | 说明 |
|---------|---------|------|
| /auth/** | auth-service | 认证接口 |
| /user/** | user-service | 用户接口 |
| /course/** | course-service | 课程接口 |
| /score/** | score-service | 成绩接口 |
| /class/** | class-service | 班级接口 |
| /ai/** | ai-service | AI 接口 |
| /file/** | file-service | 文件接口 |
| /message/** | message-service | 消息接口 |
| /monitor/** | monitor-service | 监控接口 |

## AI 功能详解

系统集成 **LangChain4j** 框架，支持三大 AI 提供商：

| AI 提供商 | 默认模型 | 说明 |
|-----------|---------|------|
| DeepSeek | deepseek-chat | 默认 AI 提供商 |
| OpenAI | gpt-4o-mini | 兼容 OpenAI 接口 |
| Ollama | qwen2.5:7b | 本地部署大模型 |

### 六大 AI 功能

1. **智能问答** — 基于 LangChain4j ChatLanguageModel，支持 20 条消息窗口记忆，RAG 知识库检索（MySQL 全文检索 + Milvus 向量检索），AI Agent 工具调用
2. **成绩预测** — 基于历史成绩、课程平均分、出勤率、平时成绩等多维数据分析，生成预测分数和风险等级
3. **评语生成** — 支持学期评语和日常评语，基于成绩数据自动生成鼓励性评语
4. **风险预警** — 支持单学生/班级/全量检测，基于平均分、出勤率综合评估，AI 分析 + 规则兜底
5. **学习分析** — 综合分析成绩、课程、出勤率，输出强弱项和学习建议
6. **智能排课** — 基于年级和学期生成课表建议

## 数据库设计

系统共包含 20 张数据表：

| 表名 | 说明 |
|------|------|
| sys_user | 系统用户表 |
| sys_role | 角色表 |
| sys_user_role | 用户角色关联表 |
| sys_permission | 权限表（目录/菜单/按钮） |
| sys_role_permission | 角色权限关联表 |
| student_info | 学生信息表 |
| teacher_info | 教师信息表 |
| class_info | 班级表 |
| course_category | 课程分类表 |
| course_info | 课程表 |
| course_selection | 选课记录表 |
| score_info | 成绩表（含绩点/等级/排名） |
| sys_config | 系统配置表 |
| sys_notice | 系统公告表 |
| sys_oper_log | 操作日志表 |
| sys_message | 消息记录表 |
| sys_file | 文件表 |
| ai_chat_record | AI 对话记录表 |
| ai_score_prediction | AI 成绩预测记录表 |
| ai_comment_record | AI 评语记录表 |

## 接口文档

启动后端后访问 Knife4j 自动生成的 API 文档：

```
http://localhost:8080/doc.html
```

### 主要 API

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 认证 | POST | /auth/login | 用户登录 |
| 认证 | POST | /auth/logout | 退出登录 |
| 认证 | GET | /auth/me | 获取当前用户信息 |
| 学生 | GET | /user/student/page | 分页查询学生 |
| 学生 | POST | /user/student | 新增学生 |
| 学生 | PUT | /user/student/{id} | 编辑学生 |
| 学生 | DELETE | /user/student/{id} | 删除学生 |
| 教师 | GET | /user/teacher/page | 分页查询教师 |
| 教师 | POST | /user/teacher | 新增教师 |
| 教师 | PUT | /user/teacher/{id} | 编辑教师 |
| 班级 | GET | /class/page | 分页查询班级 |
| 班级 | POST | /class | 新增班级 |
| 课程 | GET | /course/page | 分页查询课程 |
| 成绩 | GET | /score/page | 分页查询成绩 |
| 成绩 | POST | /score | 新增成绩 |
| AI | POST | /ai/chat | AI 智能问答 |
| AI | POST | /ai/predict | AI 成绩预测 |
| AI | POST | /ai/comment | AI 评语生成 |
| AI | POST | /ai/risk-warning | AI 风险预警 |
| AI | POST | /ai/analysis | AI 学习分析 |
| AI | POST | /ai/schedule | AI 智能排课 |

## 权限体系

### RBAC 权限模型

- 三级角色：超级管理员(3) / 教师(2) / 学生(1)
- 三层权限：目录(1) / 菜单(2) / 按钮(3)
- 权限标识格式：`module:action`（如 `student:list`, `student:add`, `system:config`）
- 管理员拥有所有权限，教师拥有教学管理权限（增改，无删除），学生仅有查看权限

### 按钮级权限

前端通过 `authStore.hasPermission('xxx:xxx')` 控制按钮显示，配合后端 API 权限校验，实现双重安全保障。

## 部署

### Docker Compose 部署

```bash
# 一键启动所有服务
docker-compose -f docker/docker-compose.yml up -d
```

### Kubernetes 部署

```bash
kubectl apply -f k8s/deployment.yaml
```

## 开发指南

### 添加新功能模块

1. 在对应微服务的 `entity` 包下创建实体类
2. 在 `mapper` 包下创建 MyBatis-Flex Mapper
3. 在 `dto` / `vo` 包下创建传输对象
4. 在 `service` 包下创建 Service 接口和实现
5. 在 `controller` 包下创建 REST 控制器
6. 前端在 `api/` 下添加请求封装，在 `views/` 下创建页面
7. 在 `router/index.ts` 中添加路由
8. 在 `sql/init.sql` 中添加菜单权限

### 配置说明

各服务配置集中在 Nacos 或 `application.yml` 中管理：

```yaml
# 数据库
spring.datasource.url: jdbc:mysql://localhost:3306/student_ai_system
spring.datasource.username: root
spring.datasource.password: root

# Redis
spring.data.redis.host: localhost
spring.data.redis.port: 6379

# Sa-Token
sa-token.timeout: 2592000       # Token 过期（30天）
sa-token.active-timeout: 1800   # 无操作超时（30分钟）
```

## 系统配置

系统配置存储在 `sys_config` 表中，支持在线修改：

| 配置键 | 默认值 | 说明 |
|--------|--------|------|
| site.name | AI 智慧学生管理系统 | 站点名称 |
| ai.provider | DeepSeek | AI 提供商 |
| ai.model | deepseek-chat | AI 模型 |
| ai.enabled | true | 是否启用 AI |
| risk.enabled | true | 是否启用风险预警 |
| session.timeout | 1800 | 会话超时时间（秒） |
| upload.max-size | 100 | 最大上传大小（MB） |

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 开源。

---

<div align="center">

**如果这个项目对你有帮助，请给一个 Star 支持一下！**

</div>
