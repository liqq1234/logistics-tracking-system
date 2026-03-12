# 规范增量：P0 核心需求 (p0-core-features)

## 新增需求：核心功能 - 1

### 需求：数据库物理模型初始化
1.  **目标**: 在 MySQL 环境下创建物流系统的核心数据表。
2.  **内容**:
    *   `user`: 消费者信息表。
    *   `courier`: 快递员/网点人员信息表。
    *   `admin`: 系统管理员信息表。
    *   `logistics_order`: 物流订单主表。
    *   `logistics_trace`: 订单流转明细表。
    *   `station`: 物理物流网点信息表。
    *   `logistics_exception`: 物流异常记录表。
3.  **约束**:
    *   必须应用 `schema_logistics_system.sql` 文件。
    *   包含测试账号和初始网点数据。

#### 场景：首次部署环境
*   **前提条件**: 获取 MySQL 连接信息并通过 `application.yml` 配置。
*   **动作**: 执行 `logistics-server/src/main/resources/schema_logistics_system.sql` (通常手动或通过集成命令工具)。
*   **期望结果**: 数据库 `logistics_manage` 已建立，且 `admin` 表中包含默认账号 `admin/123456`。

### 需求：统一身份认证 (Login API)
1.  **目标**: 提供一个统一的 API 入口验证多角色的登录凭证。
2.  **API**: `POST /api/auth/login`
3.  **输入参数**:
    *   `username` (string): 登录账号 (账号或工号)。
    *   `password` (string): 登录密码。
    *   `roleType` (int): 角色类型 (1:消费者, 2:快递员, 3:管理员)。
4.  **业务逻辑**:
    *   如果是 `roleType=3`，在 `admin` 表中查询。
    *   如果是 `roleType=2`，在 `courier` 表中查询。
    *   如果是 `roleType=1`，在 `user` 表中查询。
    *   认证成功：返回统一的 `CommonResult` 成功响应，包含 Session/Token。
    *   认证失败：返回统一的 `ResultCode.VALIDATE_FAILED` (404) 或 `unauthorized` 错误。

#### 场景：管理员登录后台
*   **动作**: 向 `/api/auth/login` 发送 `{ "username": "admin", "password": "123456", "roleType": 3 }`。
*   **期望结果**: 返回 200 OK，包含管理员用户信息。

### 需求：物流轨迹公开查询 (Trace API)
1.  **目标**: 提供外部公开的运单状态查询功能，支持消费者无需登录查看包裹流转。
2.  **API**: `GET /api/trace/query/{orderNo}`
3.  **返回结构**:
    *   `order`: 订单基本信息（包括发件人姓名、收件人城市、物品名、重量、当前状态）。
    *   `traces`: 完整的轨迹列表（包含发生时间、节点描述、操作人、地点），按时间倒序排列。

#### 场景：根据运单号查询时间轴
*   **前提条件**: 系统中存在运单号为 `ORDER123456789` 的正常订单及关联轨迹。
*   **动作**: 调用 `GET /api/trace/query/ORDER123456789`。
*   **期望结果**: 返回包含订单状态信息的 JSON 响应，轨迹列表展示 “[202X-XX-XX] 您的包裹已到达广州总部分拨中心” 等节点。
