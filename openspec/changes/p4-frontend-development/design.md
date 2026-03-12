# 设计文档：前端架构与交互设计 (p4-frontend-development)

## 1. 前端技术栈设计

- **框架**: Vue 3.x
- **构建工具**: Vite (快)
- **UI 库**: Element Plus
- **图表**: ECharts
- **地图**: AMap (高德地图) JS API 2.0
- **数据流**: Vue Router 4 + Pinia (存储用户信息与 Token)

## 2. 交互逻辑细节

### 2.1 登录与权限分流
- 登录后，根据 `roleType` 跳转至不同 Dashboard:
  - `1`: 消费者 -> /user/orders
  - `2`: 快递员 -> /courier/tasks
  - `3`: 管理员 -> /admin/dashboard

### 2.2 地图渲染逻辑
- 调用 `/api/trace/query/{no}` 接口。
- 取出 `mapPoints` 数组（正序经纬度）。
- 使用高德地图 `AMap.Polyline` 进行轨迹连线。
- 起点使用蓝点（Sender），终点使用红点（Receiver），中间节点使用图标标识。

### 2.3 异常高亮设计
- 在物流追踪时间轴中，如果检测到 `isException = true`，对应的节点描述文本渲染为红色，并弹出异常处理信息。

## 3. UI 主题
- **主色调**: 科技蓝 `#409EFF`
- **消费者端**: 偏向服务引导，使用柔和卡片设计。
- **管理端**: 典型的侧边栏菜单布局，高效利用屏幕空间。
