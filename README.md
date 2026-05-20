# 🎓 AI 智慧学生管理系统

> 基于 Spring Cloud Alibaba + Vue3 + LangChain4j 的企业级 AI 智慧学生管理平台

## ✨ 系统亮点

- **🚀 微服务架构**: 10 个微服务模块，Spring Cloud Alibaba 全家桶
- **🤖 AI 深度集成**: 基于 LangChain4j + DeepSeek/OpenAI/Ollama
- **📊 企业级 UI**: Vue3 + Naive UI + ECharts，科技感数据大屏
- **🔐 完整权限**: Sa-Token + JWT + RBAC，精细到按钮级
- **📦 容器化部署**: Docker Compose + Kubernetes 一键部署
- **📈 百万级数据**: MySQL 8 优化 + Redis 缓存 + 分表设计

## 🏗️ 技术架构

| 层级 | 技术 |
|------|------|
| 前端 | Vue3 + TypeScript + Vite + Pinia + Naive UI + ECharts + UnoCSS |
| 网关 | Spring Cloud Gateway + Sentinel |
| 服务 | Spring Boot 3 + Spring Cloud Alibaba + OpenFeign + Seata |
| 注册配置 | Nacos |
| 认证 | Sa-Token + JWT |
| 持久层 | MyBatis-Flex + MySQL 8 |
| 缓存 | Redis (Redisson) |
| 消息 | RabbitMQ |
| AI | LangChain4j + DeepSeek + Ollama + Milvus |
| 存储 | MinIO |
| 监控 | Prometheus + Grafana + Actuator |

## 📁 项目结构

```
┌─ gateway-service/        API 网关 (8080)
├─ auth-service/           认证授权 (8081)
├─ user-service/           用户管理 (8082)
├─ course-service/         课程管理 (8083)
├─ score-service/          成绩管理 (8084)
├─ class-service/          班级管理 (8085)
├─ ai-service/             AI 智能 (8086)
├─ file-service/           文件服务 (8087)
├─ message-service/        消息通知 (8088)
├─ monitor-service/        服务监控 (8089)
├─ student-common/         公共模块
├─ student-admin-web/      Vue3 前端
├─ sql/                    数据库脚本
├─ docker/                 Docker 部署
└─ k8s/                    K8s 部署
```

## 🚀 快速启动

```bash
# 1. 启动中间件
docker-compose -f docker/docker-compose.yml up -d mysql redis nacos

# 2. 初始化数据库
mysql -u root -p < sql/init.sql
mysql -u root -p < sql/ai_knowledge_base.sql

# 3. 启动后端
mvn clean install -DskipTests -T 4
mvn spring-boot:run -pl gateway-service,auth-service,user-service,ai-service

# 4. 启动前端
cd student-admin-web && npm install && npm run dev
```

## 🎯 AI 功能

- 💬 **智能问答**: DeepSeek/OpenAI 驱动的校园知识问答
- 📈 **成绩预测**: 多维数据预测挂科风险和学习趋势
- 📝 **自动评语**: AI 生成班主任评语和学期总结
- ⚠️ **风险预警**: 实时检测成绩波动和异常行为

## 📊 核心指标

- 后端吞吐: 2000+ QPS (单节点)
- 接口响应: < 50ms (缓存命中)
- 部署启动: < 30s (Docker Compose)
- 数据库容量: 支持千万级数据

## 📄 许可

Apache License 2.0
