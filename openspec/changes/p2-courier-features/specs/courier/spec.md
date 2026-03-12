# 规范：快递员操作能力 (p2-courier-features)

## 新增需求：自动化状态驱动同步
减少人为操作失误，系统应通过轨迹描述自动同步订单主状态。

#### 场景：录入揽收轨迹同步更新状态
- **前提**：快递员 gdy001 已登录，持有待处理订单 LS1001 (status=0)。
- **操作**：调用 `POST /api/courier/trace/add`，ActionType 为 "已揽收"。
- **结果**：
  - `logistics_trace` 表新增一条揽收记录。
  - `logistics_order` 表中 LS1001 的 `status` 自动变为 1。

## 新增需求：异常情况原子操作
异常不仅是一条记录，更应告知全链路。

#### 场景：上报物流破损
- **前提**：快递员在运输途中发现包装破损。
- **操作**：调用 `/api/courier/exception/report`。
- **结果**：
  - `logistics_exception` 表增加明细。
  - 订单标志 `is_exception` 置为 true。
  - 消费者在物流轨迹中看到显眼的红色“异常”标记。
