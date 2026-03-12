# 设计文档：后台管理系统与统计分析设计 (p3-admin-features)

## 1. 全局统计看板数据模型

为了适配前端 ECharts，后端将提供以下格式的数据聚合接口：

- **趋势统计 (`/api/admin/statistics/trend`)**: 
  - 返回最近 7 天的每日发货量。
  - SQL 逻辑: `SELECT DATE(create_time), COUNT(*) FROM logistics_order GROUP BY 1`。
- **状态统计 (`/api/admin/statistics/status`)**: 
  - 返回各状态订单的数量分布。
  - 数据格式: `[{name: '已签收', value: 100}, ...]`.

## 2. 用户与网点管理

- 提供统一的 CRUD 模式，对应 `UserMapper`, `CourierMapper`, `StationMapper`。
- 新增/更新用户时，需验证用户名唯一性。

## 3. 异常干预闭环

- 管理员在处理异常建议时，需要执行如下事务操作：
  - 更新 `logistics_exception` 状态为“已解决(2)”，记录 `handle_result`。
  - 将 `logistics_order` 的 `is_exception` 重置为 `false`。
  - 在 `logistics_trace` 插入一条“管理员已处理异常”的物流记录，透明化告知全链路。

## 4. 安全防护

- 利用 Shiro 拦截器定义 `/api/admin/** = authc, roles[admin]`（如果配置了角色过滤）或在 Controller 中手动校验 ShiroPrincipal 中 Prefix 为 "3:"。
