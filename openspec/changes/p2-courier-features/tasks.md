# 任务清单：P2 快递员端功能实施 (p2-courier-features)

## 📅 1. 基础结构准备
- [x] [P2-1.1] 创建 `TraceLogRequest`:
  - 属性：`orderNo`, `actionType`, `nodeDesc`, `lng`, `lat`。
- [x] [P2-1.2] 创建 `ExceptionReportRequest`:
  - 属性：`orderNo`, `type`, `content`。

## 📅 2. Service 层增强 (核心业务)
- [x] [P2-2.1] 增强 `LogisticsTraceService`:
  - 实现 `addTraceAndNavigate(TraceLogRequest, courierInfo)` 方法，内部处理状态码映射。
- [x] [P2-2.2] 创建 `LogisticsExceptionService`:
  - 实现 `reportException(ExceptionReportRequest, courierInfo)`，处理多表写入逻辑。
- [x] [P2-2.3] 提供 `listCourierTasks(courierId, stationId)` 分页查询服务。

## 📅 3. Controller 接口实现
- [x] [P3-3.1] 创建 `CourierController`:
  - `GET /api/courier/tasks`: 获取当前派件/揽件任务。
  - `POST /api/courier/trace/add`: 节点扫码录入接口。
  - `POST /api/courier/exception/report`: 异常上报接口。

## 📅 4. 验证与联调
- [x] [P4-4.1] 更新 `ShiroConfig`:
  - 限制 `/api/courier/**` 必须登录且拥有快递员权限。
- [ ] [P4-4.2] 流程测试（待人工进行）：
  - 以 `roleType=2` 登录 -> 调用 `/api/courier/trace/add` ("正在派送") -> `GET /api/trace/query/{orderNo}` 验证状态变更且看到经纬度信息。
