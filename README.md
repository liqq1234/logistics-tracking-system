# 电商物流跟踪系统 (Logistics Tracking System)

这是一个基于 **Spring Boot** 和 **Vue 3** 构建的全栈物流跟踪管理系统。本系统旨在提供实时运单物流信息查询、地图轨迹展示及后台异常管理等核心功能。

## 🌟 项目特性

- **运单全生命周期追踪**：从揽收到签收的全程状态流转。
- **高德地图可视化**：利用 AMap SDK 实现物流网点与包裹实时位置的地图展示。
- **异常干预机制**：快递员可上报异常，管理员介入处理，确保物流通畅。
- **精美仪表盘**：前端集成 ECharts，提供直观的数据分析报表。
- **安全保障**：后端集成 Apache Shiro 进行权限控制。

## 🛠️ 技术栈

### 后端 (logistics-server)
- **核心框架**：Spring Boot 2.7.18
- **持久层**：MyBatis Plus 3.5.3.1
- **数据库**：MySQL 8.0+
- **权限管理**：Apache Shiro
- **工具类**：Hutool, Lombok, Fastjson

### 前端 (logistics-web)
- **框架**：Vue 3.5 (SFC)
- **构建工具**：Vite 7.x
- **UI 组件库**：Element Plus
- **状态管理**：Pinia
- **可视化**：ECharts, 高德地图 API (@amap/amap-jsapi-loader)
- **网络请求**：Axios

---

## 🚀 部署与运行指南

要使整个项目运行起来，请按照以下步骤操作：

### 1. 数据库准备 (Database Setup)
1. 安装 MySQL (建议 8.0 及以上版本)。
2. 创建一个名为 `logistics_manage` 的数据库。
3. 执行 `logistics-server/src/main/resources/sql/schema_logistics_system.sql` 文件中的 SQL 脚本，以初始化表结构和测试数据。

### 2. 后端部署 (Backend Setup)
1. 进入 `logistics-server` 目录。
2. 打开 `src/main/resources/application.yml`，修改 `spring.datasource.password` 为你本地的数据库密码。
3. 使用 Maven 构建项目：
   ```bash
   mvn clean install
   ```
4. 运行后端服务：
   ```bash
   mvn spring-boot:run
   ```
   *后端接口地址：`http://localhost:8080/api`*

### 3. 前端部署 (Frontend Setup)
1. 进入 `logistics-web` 目录。
2. 安装依赖包：
   ```bash
   npm install
   ```
3. 启动开发服务器：
   ```bash
   npm run dev
   ```
   *前端预览地址：`http://localhost:3000`*

---

## 📂 项目结构描述

```text
├── logistics-server        # Spring Boot 后端源码
│   ├── src/main/java       # 核心业务代码
│   ├── src/main/resources  # 配置文件及 SQL 脚本
│   └── pom.xml             # Maven 依赖管理
├── logistics-web           # Vue 3 前端源码
│   ├── src/                # 前端组件及逻辑
│   ├── package.json        # 前端依赖配置
│   └── vite.config.js      # Vite 构建配置
└── README.md               # 项目部署说明文档
```

## 🔐 默认账户
- **管理员**: admin / 123456
- **普通用户**: user / 123456
- **快递员**: courier / 123456

---

## 📄 开源协议
MIT License
