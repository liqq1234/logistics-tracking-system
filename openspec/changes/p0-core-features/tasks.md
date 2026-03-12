# 任务列表：P0 核心功能实现 (p0-core-features)

## 状态说明
- [ ] 待执行
- [x] 已完成
- [>] 处理中

---

## 📅 1. 数据库初始化 (Database Setup)
- [x] [P0-1.1] 应用 `schema_logistics_system.sql` 脚本：
  - SQL 文件已存在于项目根目录，包含 7 张表结构及测试数据。
  - ⚠️ **用户需手动导入**: 在 MySQL 中执行 `schema_logistics_system.sql`。
- [x] [P0-1.2] 更新 `application.yml`:
  - 配置了数据库连接、Jackson 时间序列化、MyBatis-Plus 全局配置。
  - ⚠️ **用户需确认**: `application.yml` 中 `password: 123456`，请改为实际 MySQL 密码。

## 📅 2. 身份认证模块 (Authentication)
- [x] [P0-2.1] 创建 `AuthService` 接口与 `AuthServiceImpl`:
  - 实现三角色（User/Courier/Admin）按 `roleType` 路由验证逻辑。
  - 验证通过后使用 Shiro `subject.login()` 绑定 Session。
- [x] [P0-2.2] 实现 `AuthController`:
  - `POST /api/auth/login` — 统一登录接口。
  - `POST /api/auth/logout` — 登出接口。
  - `GET /api/auth/unauthorized` — Shiro 未授权跳转。
- [x] [P0-2.3] 增强 `ShiroConfig`:
  - `LogisticsRealm` 接入真实 Mapper 做数据库密码校验。
  - Principal 格式设计为 `roleType:username`（如 `3:admin`）。
  - `AdminMapper/UserMapper/CourierMapper` 各增加 `selectByUsername` 方法。

## 📅 3. 核心业务：物流轨迹查询 (Logistics Trace)
- [x] [P0-3.1] 实现 `LogisticsOrderService` + `LogisticsOrderServiceImpl`:
  - `getByOrderNo(orderNo)` — 按运单号查订单。
- [x] [P0-3.2] 实现 `LogisticsTraceService` + `LogisticsTraceServiceImpl`:
  - `listByOrderNo(orderNo)` — 按运单号查轨迹，`happen_time` 倒序。
  - `addTrace(trace)` — 新增节点（供快递员端 P1 阶段使用）。
- [x] [P0-3.3] 创建 `TraceController`:
  - `GET /api/trace/query/{orderNo}` — 公开接口，无需登录。
  - 包含姓名脱敏（张三 → 张**）。
- [x] [P0-3.4] 创建 VO/DTO:
  - `LoginRequest.java` — 登录请求。
  - `LoginVO.java` — 登录成功响应。
  - `OrderDetailVO.java` — 订单 + 物流时间轴。

## ✅ 4. 验证与部署说明
- [ ] [P0-4.1] 用户需完成：导入数据库、修改密码后重启服务，再测试登录接口。
- [ ] [P0-4.2] 用户需完成：调用 `GET /api/trace/query/{orderNo}` 验证初始数据返回。
