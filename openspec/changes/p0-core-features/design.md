# 设计文档：P0 核心功能实现 (p0-core-features)

## 架构逻辑与权衡
由于本项目针对三种不同的主体（消费者、快递员、管理员），身份认证（Authentication）是设计难点。

### 1. 多表身份认证处理方案
本项目采用 **多表统一鉴权 (LogisticsRealm)** 的方案。
- **背景**: `User`, `Courier`, `Admin` 存放在三张独立的业务表中（符合 任务书 对角色的严格区分）。
- **逻辑**: 在 `LogisticsRealm` 中，根据登录请求携带的 `roleType`（或依次尝试从 Admin -> Courier -> User）查询对应表的凭据。
- **优点**: 保持数据库表结构的业务清晰度。
- **配置**: 仍然使用单域 Shiro 方案，但在认证过程中逻辑分发表。

### 2. 物流轨迹时序查询设计
- **挑战**: 物流轨迹 (`LogisticsTrace`) 数据随时间线性膨胀，查询效率直接影响核心体验。
- **方案**: 
    - 数据库层面：建立复合索引 `idx_order_no_time(order_no, happen_time DESC)`。
    - API 层面：提供按 `order_no` 的单次加载轨迹。初期不需要分页，单笔运单轨迹节点有限（通常 < 50）。
    - 接口规范：返回一个包含订单状态 (`status`)、基本信息（发/收件人脱敏）和完整轨迹列表 (`traces`) 的复合对象。

### 3. RESTful 风格约定
- 认证：`POST /api/auth/login` (Body: {username, password, type})
- 物流详情：`GET /api/trace/query/{orderNo}`

### 4. 权限与放行
按照任务书，物流查询应当是公开的（就像我们在顺丰官网查件一样），因此在 `ShiroConfig` 中专门配置了 `/api/trace/query/**` 为 `anon` (匿名访问)。其余管理操作需要登录。
