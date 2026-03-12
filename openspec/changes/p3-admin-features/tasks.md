# 任务清单：P3 管理员端功能实施 (p3-admin-features)

## 📅 1. 管理服务层 (Services)
- [x] [P3-1.1] 增强 `LogisticsOrderService`:
  - 实现 `adminOrderSearch(OrderQueryParam, pageNum, pageSize)`：支持多条件动态模糊检索。
- [x] [P3-1.2] 增强 `LogisticsExceptionService`:
  - 实现 `listAllExceptions()` 及 `resolveException(id, result, adminId)`。
- [x] [P3-1.3] 创建 `StatisticsService`:
  - 实现看板数据的聚合统计逻辑（发货趋势、状态占比），支持 ECharts。

## 📅 2. 管理层 API (Controllers)
- [x] [P3-2.1] 创建 `AdminUserController`:
  - 管理全平台用户（User/Courier/Station）的分页查询与增加接口。
- [x] [P3-2.2] 创建 `AdminOrderController`:
  - 全局订单查询、异常列表、异常解除。
- [x] [P3-2.3] 创建 `AdminStatisticsController`:
  - 提供 `/api/admin/dashboard` 看板聚合数据接口。

## 📅 3. 权限与集成验证
- [x] [P3-3.1] 更新 `ShiroConfig`:
  - 设置 `/api/admin/**` 为 `authc` 拦截（角色权限通过 Principal 校验实现）。
- [ ] [P3-3.2] 完整流程回归测试（待人工）：
  - 快递员上报异常 -> 管理员后台解除异常 -> 消费者查看到正常标记。
