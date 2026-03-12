# 设计文档：消费者业务逻辑及安全性方案 (p1-consumer-features)

## 1. 接口设计策略

### 1.1 订单列表分类策略
为了满足任务书中“区分状态”的要求，后端不创建多个接口，而是通过 `status` 参数进行过滤：
- `type=all`: 全部订单
- `type=pending`: 待发货 (status=0)
- `type=transporting`: 运输中 (status=1,2,3)
- `type=finished`: 已完成 (status=4)

### 1.2 地图轨迹数据结构
在 `OrderDetailVO` 中新增 `List<MapCoordinate> mapPath` 字段：
```java
public class MapCoordinate {
    private BigDecimal lng;
    private BigDecimal lat;
}
```
后端负责将 `LogisticsTrace` 中的经纬度按时间顺序平铺，供前端直接连线。

## 2. 安全性设计 (Shiro + Logic)

### 2.1 身份校验
使用 Shiro 的 `Subject.getPrincipal()` 获取当前登录的 `roleType:username`。如果是消费者（roleType=1），则从数据库加载 `userId`。

### 2.2 数据权限 (Row-Level Security)
所有的 SQL 查询（Mapper 层面）必须带上 `user_id = #{currentUserId}` 限制，防止通过猜测 `orderNo` 越权访问他人运单。

## 3. 状态机流转
1. **确认签收**：仅允许订单状态从 3 (正在派送) 改为 4 (已签收)。
2. **评价**：仅允许状态为 4 (已签收) 且尚未评价的订单进行操作。
