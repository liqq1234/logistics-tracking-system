# 任务清单：P1 消费者端功能实施 (p1-consumer-features)

## 📅 1. 基础结构准备
- [x] [P1-1.1] 更新 `OrderDetailVO`:
  - 增加 `mapPoints`（坐标列表）、`scoreSpeed`、`scoreService` 字段。
  - 增加 `MapPoint` 内部静态类（lng + lat）。
- [x] [P1-1.2] 创建 `OrderReviewRequest`:
  - 包含 `orderNo`, `speedScore`（1-5）, `serviceScore`（1-5）字段，含 Validation 注解。

## 📅 2. Service 层增强
- [x] [P1-2.1] 在 `LogisticsOrderService` / `LogisticsOrderServiceImpl` 中实现：
  - `listUserOrders(userId, statusType, pageNum, pageSize)`: 分页+多状态过滤（pending/transporting/finished/all）。
  - `confirmReceipt(orderNo, userId)`: 二次校验消费者归属权 + 状态 3→4 变更。
  - `submitReview(reviewReq, userId)`: 严格验证归属权 + 状态 已签收 + 防重复评价。

## 📅 3. Controller 接口实现
- [x] [P1-3.1] 创建 `UserOrderController`:
  - `GET /api/user/orders` — 分页获取我的订单，支持 type 筛选。
  - `POST /api/user/orders/confirm` — 确认签收接口。
  - `POST /api/user/orders/review` — 提交评价接口。
  - 所有接口通过 Shiro Principal 解析当前用户 ID 实现越权防护。
- [x] [P1-3.2] 更新 `TraceController`:
  - 自动组装时间**正序**的 `mapPoints` 坐标列表（过滤无经纬度的节点）。
  - 在 VO 中携带 `scoreSpeed` / `scoreService` 评分字段。

## 📅 4. 权限与验证
- [x] [P1-4.1] 更新 `ShiroConfig`:
  - 将 `/user/**` 路径设置为 `authc`（必须登录）。
- [ ] [P1-4.2] 用户验证（待人工测试）:
  - 使用 `POST /api/auth/login` 以 roleType=1 登录，再调用 `/api/user/orders`。
  - 尝试操作其他用户运单，预期返回"不属于您"的错误信息。
