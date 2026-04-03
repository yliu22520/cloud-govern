# Cloud Govern - 轻量级微服务治理平台

[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.0-blue.svg)](https://spring.io/projects/spring-cloud)
[![Vue](https://img.shields.io/badge/Vue-3.4-green.svg)](https://vuejs.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📖 项目简介

Cloud Govern 是一个基于 Spring Cloud Alibaba 的轻量级微服务治理平台，提供统一的服务注册管理、配置中心管理、服务监控、API 网关管理和系统权限管理能力。

## ✨ 主要特性

- 🚀 **服务注册管理**：基于 Nacos 的服务实例管理、健康检查
- ⚙️ **配置中心管理**：配置编辑、版本控制、历史回滚
- 📊 **服务监控**：服务健康状态、基础指标监控、告警规则
- 🔐 **权限管理**：RBAC 模型、用户/角色/菜单管理、JWT 认证
- 🌐 **API 网关**：路由规则、限流熔断、日志审计
- 🎨 **现代化 UI**：Vue 3 + TypeScript + TDesign 企业级设计

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 编程语言 |
| Spring Boot | 3.2.2 | 基础框架 |
| Spring Cloud | 2023.0.0 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 阿里巴巴微服务套件 |
| Nacos | 2.3+ | 服务注册与配置中心 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| Sa-Token | 1.37.0 | 权限认证框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存与会话存储 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4+ | 渐进式 JavaScript 框架 |
| TypeScript | 5.0+ | 类型安全 |
| TDesign | 1.0+ | 腾讯开源企业级设计系统 |
| Pinia | 2.1+ | 状态管理 |
| Vue Router | 4.2+ | 路由管理 |
| Vite | 5.0+ | 构建工具 |
| Axios | 1.6+ | HTTP 客户端 |

## 📁 项目结构

```
cloud-govern/
├── cloud-govern-common       # 公共模块（常量、枚举、异常、工具类）
├── cloud-govern-gateway      # API 网关服务（路由、认证、限流）
├── cloud-govern-auth         # 认证授权服务（登录、JWT、权限）
├── cloud-govern-system       # 系统管理服务（用户、角色、菜单）
├── cloud-govern-registry     # 服务注册管理服务（Nacos 对接）
├── cloud-govern-config       # 配置中心管理服务（Nacos Config 对接）
├── cloud-govern-monitor      # 服务监控服务（指标采集、告警）
├── cloud-govern-ui           # 前端应用（Vue 3 + TypeScript）
├── docker                    # Docker 部署配置
└── scripts                   # 脚本工具
```

## 🚀 快速开始

### 环境要求

- JDK 21+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- Nacos 2.3+

### 1. 克隆项目

```bash
git clone https://github.com/your-repo/cloud-govern.git
cd cloud-govern
```

### 2. 初始化数据库

```bash
mysql -u root -p < scripts/sql/schema.sql
mysql -u root -p < scripts/sql/data.sql
```

### 3. 启动 Nacos

```bash
cd docker
docker-compose up -d nacos mysql redis
```

### 4. 启动后端服务

```bash
# 编译项目
./mvnw clean install -DskipTests

# 启动各个服务
java -jar cloud-govern-registry/target/cloud-govern-registry.jar
java -jar cloud-govern-auth/target/cloud-govern-auth.jar
java -jar cloud-govern-system/target/cloud-govern-system.jar
java -jar cloud-govern-gateway/target/cloud-govern-gateway.jar
```

### 5. 启动前端

```bash
cd cloud-govern-ui
npm install
npm run dev
```

访问 http://localhost:5173 即可使用系统。

## 🔧 配置说明

### 环境变量配置

在 `cloud-govern-config/src/main/resources/application.yml` 中配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/cloud_govern?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: ""

nacos:
  server-addr: localhost:8848
  namespace: your_namespace
```

## 📋 功能模块

### 已实现功能

- [x] 用户登录认证（Sa-Token + JWT）
- [x] 用户管理（CRUD、重置密码、状态管理）
- [x] 角色管理（CRUD、权限分配）
- [x] 菜单管理（树形结构、按钮权限）
- [x] API 网关路由
- [x] 全局异常处理
- [x] 统一响应格式
- [x] 操作日志记录

### 规划中功能

- [ ] 服务注册管理（Nacos 对接）
- [ ] 配置中心管理（版本控制、历史回滚）
- [ ] 服务监控（指标采集、告警通知）
- [ ] 限流熔断规则管理
- [ ] 操作审计日志
- [ ] 多租户支持

## 📄 API 文档

启动服务后访问：http://localhost:8080/doc.html

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

## 📝 更新日志

### v1.0.0 (2026-02-13)

- ✨ 初始版本发布
- ✨ 基础用户权限管理
- ✨ 认证授权服务
- ✨ API 网关集成

## 📄 许可证

MIT License

## 👥 联系方式

- Email: your-email@example.com
- Issues: [GitHub Issues](https://github.com/your-repo/cloud-govern/issues)
