---
description: 智流项目全链路通用环境初始化脚本 (自适应探测版)
---

# 🛠️ 全链路通用初始化工作流 (Universal Setup)

当接收到此指令时，助手应按照以下“泛化”逻辑执行，而非依赖硬编码路径：

### 🔍 第一阶段：资源探测
- **SQL 探测**: 扫描当前工作空间所有 `.sql` 文件，识别包含 `CREATE DATABASE` 或核心业务表的初始化脚本。
- **后端探测**: 寻找包含 `pom.xml` 的目录，并定位其 `src/main/resources/application.yml` 或 `application.properties`。
- **前端探测**: 寻找包含 `package.json` 和 `vite.config.js` 的目录。

### 🚀 第二阶段：自动化部署 (// turbo-all)
1. **数据库静默安装**: 
   - 询问用户密码或读取环境变量。
   - 命令: `mysql -u root -p[PASSWORD] -e "source [DETECTED_SQL_FILE]"`
2. **连接串自修复**: 
   - 自动解析 SQL 文件中的数据库名 (`USE [DB_NAME]`)。
   - 自动修改后端配置文件中的 `url`, `username`, `password` 字段，确保对齐。
3. **前端依赖补全**: 
   - 进入探测到的前端目录。
   - 执行 `npm install` (若 node_modules 不存在)。
4. **端口占用检查**: 
   - 检查 8080 (后端) 和 3000 (前端) 端口，若占用则提醒用户关闭。

### 📋 第三阶段：健康检查
- 尝试通过 `run_command` 进行简单的 `mvn clean compile` 测试。
- 验证前端 `vite.config.js` 中的代理是否指向正确的后端 Context-path。
