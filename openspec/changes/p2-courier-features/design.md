# 设计文档：快递员业务流转与状态机设计 (p2-courier-features)

## 1. 轨迹与状态联动逻辑 (核心)

为了保证数据一致性，当调用 `addTrace` 时，系统将自动根据 `actionType` 更新 `logistics_order` 的 `status`：

| 录入动作 (ActionType) | 对应订单状态 (Status) | 物理含义 |
|-------------------|-------------------|----------|
| 已揽收 / 站点入库    | 1                 | 已揽收 |
| 运输中 / 发往下一站  | 2                 | 运输中 |
| 正在派送 / 派送中    | 3                 | 正在派送 |
| 用户已签收          | 4                 | 已签收 |

## 2. 异常上报逻辑

当发生异常时：
1. 向 `logistics_exception` 插入一条记录（含订单号、异常描述）。
2. 同时向 `logistics_trace` 插入一条类型为“异常”的轨迹。
3. 更新 `logistics_order` 的 `is_exception` 标识为 `true`。

## 3. 任务分配查询逻辑

为了简化设计，任务列表通过以下逻辑确定：
- **待揽收**：订单所在 `station_id` 等于当前快递员所属网点，且 `status = 0`。
- **待派送**：订单 `receiver_city` 匹配且已到达本网点，且 `status = 2`。

## 4. 事务保证

使用 `@Transactional` 注解包裹 Controller 调用的 Service 方法，确保轨迹增加和状态更新要么同时成功，要么同时回滚。
