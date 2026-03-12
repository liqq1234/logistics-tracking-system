# 提案：P0 核心功能实现 (p0-core-features)

## 目的
初始化数据库结构，并实现电商物流跟踪系统的核心后端功能：多角色登录认证与实时物流轨迹查询。这是整个系统的基石。

## 变更描述
1.  **数据库初始化**: 应用 `schema_logistics_system.sql` 脚本，创建 `user`, `admin`, `courier`, `logistics_order`, `logistics_trace`, `station`, `logistics_exception` 表。
2.  **身份认证 (Authentication)**:
    *   实现 `AuthController` 提供统一登录接口。
    *   扩展 `ShiroConfig` 接入数据库进行真实鉴权（目前是 Mock）。
    *   区分 `User`, `Courier`, `Admin` 三种角色（基于表区分）。
3.  **物流追踪 (Logistics Tracking)**:
    *   实现 `TraceController` 提供根据运单号查询完整轨迹（时间轴数据）的接口。
    *   实现 `LogisticsOrderService` 与 `LogisticsTraceService` 处理核心逻辑。

## 涉及模块
- `logistics-server/src/main/resources/schema_logistics_system.sql` (应用)
- `logistics-server/src/main/java/com/logistics/config/ShiroConfig.java` (增强)
- `logistics-server/src/main/java/com/logistics/controller/AuthController.java` (新增)
- `logistics-server/src/main/java/com/logistics/controller/TraceController.java` (新增)
- `logistics-server/src/main/java/com/logistics/service/` (新增一系列接口与实现)

## 验收标准
1.  数据库中所有 7 张表创建成功，且包含初始测试数据。
2.  可以使用 `admin/123456` 成功调用登录接口并获取 Token/Session。
3.  提供运单号后，可以查询到按时间倒序排列的物流节点信息（符合 `CommonResult` 规范）。
