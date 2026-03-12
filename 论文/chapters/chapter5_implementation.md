# 第五章 系统详细设计与实现

本章在第四章概要设计的基础上，深入各核心功能模块的详细设计思路和代码实现逻辑。首先说明系统的开发环境配置，随后按照公共服务模块、消费者子系统、快递员子系统和管理员子系统的顺序，对每个模块的关键技术实现进行阐述，重点分析核心算法、设计模式和工程难点的解决方案。

## 5.1 开发环境配置

### 5.1.1 软件开发环境

本系统的开发与运行所依赖的软件环境如表5-1所示。

表5-1 系统软件开发环境

| 类别 | 名称 | 版本 |
|------|------|------|
| 编程语言 | Java | 1.8 |
| 后端框架 | Spring Boot | 2.7.18 |
| 持久层框架 | MyBatis-Plus | 3.5.3.1 |
| 安全框架 | Apache Shiro | 1.12.0 |
| 前端框架 | Vue.js | 3.5 |
| UI组件库 | Element Plus | 2.13 |
| 图表库 | ECharts | 6.0 |
| 前端构建工具 | Vite | 7.3 |
| 状态管理 | Pinia | 3.0 |
| 数据库 | MySQL | 8.0 |
| 项目构建工具 | Maven | 3.8+ |

后端项目通过Maven进行依赖管理，在pom.xml中声明Spring Boot父工程版本为2.7.18，并引入spring-boot-starter-web、spring-boot-starter-aop、spring-boot-starter-validation等核心起步依赖。数据库连接使用mysql-connector-j驱动，工具类库引入了Hutool 5.8.20和FastJSON 1.2.83。前端项目使用npm进行包管理，核心依赖包括vue@3.5.25、element-plus@2.13.3、echarts@6.0.0、vue-router@5.0.3、pinia@3.0.4以及@amap/amap-jsapi-loader@1.0.1。

### 5.1.2 硬件开发环境

开发机配备Intel Core i5及以上处理器、16GB内存和256GB固态硬盘，操作系统为Windows 11。系统部署推荐配置为2核CPU、4GB内存的云服务器。

## 5.2 多角色统一认证模块的实现

### 5.2.1 工程难点分析

本系统需要支持消费者、快递员和管理员三种角色的登录认证，而三类用户的账号信息分别存储在user、courier和admin三张不同的数据库表中。传统方案是为每种角色设计独立的登录接口和认证逻辑，但这种方式会导致认证代码的大量重复，且不利于后续角色的扩展。核心工程难点在于：如何在单一登录入口和统一的Shiro安全框架下，实现对三张不同用户表的动态路由认证。

### 5.2.2 设计方案——Principal路由机制

针对上述难点，本系统设计了基于Principal路由的统一认证方案。其核心思路是将角色类型信息编码到Shiro的身份标识（Principal）字符串中，格式为"roleType:username"（例如"3:admin"表示管理员角色的admin用户）。

该方案分为三个层次实现：

第一层，AuthServiceImpl中的登录验证。该方法接收roleType、username和password三个参数，根据roleType值（1=消费者、2=快递员、3=管理员）调用对应Mapper查询用户并校验密码。校验通过后将roleType和username拼接为Principal字符串，通过Shiro的UsernamePasswordToken绑定到当前会话。核心代码如下：

```java
public CommonResult<?> login(int roleType, String username, String password) {
    Object userObj = null;
    switch (roleType) {
        case 3:
            Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username));
            if (admin != null && admin.getPassword().equals(password)) userObj = admin;
            break;
        case 2:
            Courier courier = courierMapper.selectOne(
                new LambdaQueryWrapper<Courier>().eq(Courier::getUsername, username));
            if (courier != null && courier.getPassword().equals(password)) userObj = courier;
            break;
        case 1:
            User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
            if (user != null && user.getPassword().equals(password)) userObj = user;
            break;
    }
    if (userObj == null) return CommonResult.failed("账号或密码不正确");
    String principal = roleType + ":" + username;
    UsernamePasswordToken token = new UsernamePasswordToken(principal, password);
    SecurityUtils.getSubject().login(token);
    return CommonResult.success(userObj);
}
```

第二层，ShiroConfig中的自定义AuthorizingRealm。doGetAuthenticationInfo方法解析Token中的Principal字符串，提取roleType和username，路由至对应表进行数据库级认证。doGetAuthorizationInfo方法根据Principal前缀分配角色标识。

第三层，各Controller中通过解析当前Subject的Principal前缀进行角色二次校验，确保消费者不能调用快递员或管理员接口。

### 5.2.3 前端登录交互实现

前端Login.vue提供角色选择卡片和登录表单。用户选择角色后输入账号密码，前端将roleType、username和password以JSON格式POST至/auth/login。登录成功后将用户信息存入Pinia Store，并根据roleType进行路由跳转。Vue Router的全局前置守卫在每次路由跳转前检查角色匹配性，实现客户端级别的访问控制。

## 5.3 物流轨迹追踪模块的实现

### 5.3.1 工程难点——双模排序问题

物流轨迹追踪面临一个关键工程难点：同一份轨迹数据需要同时服务于两种前端展示场景，且排序要求截然相反。时间轴要求按时间降序（最新在前），地图连线要求按时间升序（保证路径方向正确）。

本系统的解决方案是：从数据库获取一次降序数据供时间轴使用，然后在Java内存中对包含经纬度的子集进行正序排列生成地图坐标数组，兼顾性能和正确性。

### 5.3.2 后端实现——TraceController

TraceController的queryTrace方法执行以下流程：（1）根据运单号查询订单基本信息，不存在则返回错误；（2）查询全部轨迹记录，按时间降序排列供时间轴；（3）从降序列表中过滤有坐标的记录，按时间正序排列映射为MapPoint数组供地图；（4）收件人姓名脱敏处理；（5）组装OrderDetailVO返回。核心代码如下：

```java
@GetMapping("/query/{orderNo}")
public CommonResult<OrderDetailVO> queryTrace(@PathVariable String orderNo) {
    LogisticsOrder order = logisticsOrderService.getByOrderNo(orderNo);
    if (order == null) return CommonResult.failed("未找到运单号对应的订单");
    List<LogisticsTrace> traces = logisticsTraceService.listByOrderNo(orderNo);
    List<OrderDetailVO.MapPoint> mapPoints = traces.stream()
            .filter(t -> t.getCurrentLng() != null && t.getCurrentLat() != null)
            .sorted(Comparator.comparing(LogisticsTrace::getHappenTime))
            .map(t -> new OrderDetailVO.MapPoint(t.getCurrentLng(), t.getCurrentLat()))
            .collect(Collectors.toList());
    OrderDetailVO vo = new OrderDetailVO();
    vo.setOrderNo(order.getOrderNo());
    vo.setReceiverName(maskName(order.getReceiverName()));
    vo.setTraces(traces);
    vo.setMapPoints(mapPoints);
    return CommonResult.success(vo);
}
```

### 5.3.3 前端实现——时间轴与地图双模展示

TraceDetail.vue采用左右分栏布局。左侧使用el-timeline组件渲染物流节点列表，每个节点以卡片形式展示动作类型、描述、操作人和时间，最新节点高亮显示。右侧通过AMapLoader.load()异步加载高德地图API，创建3D视图地图实例，使用AMap.Polyline绘制轨迹连线（蓝色、5像素宽、方向箭头），在起终点放置AMap.Marker标记，调用setFitView()自适应视口。

```javascript
const AMap = await AMapLoader.load({ key: import.meta.env.VITE_AMAP_KEY, version: '2.0' })
map = new AMap.Map('map-container', { zoom: 11, viewMode: '3D', pitch: 45 })
if (mapPoints.value.length > 0) {
    const path = mapPoints.value.map(p => [p.lng, p.lat])
    const polyline = new AMap.Polyline({
        path, strokeColor: "#2563eb", strokeWeight: 5, showDir: true
    })
    map.add(polyline)
    map.setFitView()
}
```

## 5.4 订单状态机与轨迹联动模块的实现

### 5.4.1 工程难点——数据一致性保障

轨迹录入和订单状态更新是两个独立的数据库操作。若不加以控制，可能出现轨迹已写入但状态未更新，或状态已更新但轨迹缺失的数据不一致问题。

### 5.4.2 事务保护下的原子性联动

核心实现位于LogisticsTraceServiceImpl的addTraceAndNavigate方法中，该方法标注@Transactional(rollbackFor = Exception.class)。执行流程为：（1）构建LogisticsTrace实体并insert写入数据库；（2）若写入成功，调用mapActionToStatus将动作类型映射为目标状态码；（3）若目标状态不为null，通过LambdaUpdateWrapper更新订单status字段。两步操作在同一事务中执行，任一步失败则全部回滚。

mapActionToStatus方法的映射规则体现了状态机转换逻辑：动作类型包含"揽收"/"入库"映射为状态1，包含"运输"/"发往"映射为状态2，包含"派送"映射为状态3，包含"签收"映射为状态4。

```java
@Transactional(rollbackFor = Exception.class)
public boolean addTraceAndNavigate(LogisticsTrace trace) {
    trace.setHappenTime(LocalDateTime.now());
    int rows = logisticsTraceMapper.insert(trace);
    if (rows > 0) {
        Integer targetStatus = mapActionToStatus(trace.getActionType());
        if (targetStatus != null) {
            logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getOrderNo, trace.getOrderNo())
                    .set(LogisticsOrder::getStatus, targetStatus));
        }
        return true;
    }
    return false;
}
```

## 5.5 消费者子系统核心模块的实现

### 5.5.1 订单列表与动态条件查询

后端UserOrderController接收状态类型、页码和页大小参数，通过Shiro获取当前用户ID后调用LogisticsOrderService.listUserOrders()。Service层使用LambdaQueryWrapper动态拼接查询条件：eq(userId)限定用户范围，switch语句根据statusType添加状态过滤（pending→status=0，transporting→status IN(1,2,3)，finished→status=4），orderByDesc(createTime)实现时间倒序，传入Page对象实现物理分页。

前端OrderList.vue使用el-tabs提供四个状态Tab切换，el-pagination与后端分页联动，每张订单卡片展示运单号、状态标签、发收件人信息和操作按钮。

### 5.5.2 签收确认与服务评价

签收确认由LogisticsOrderServiceImpl.confirmReceipt()实现。该方法首先校验订单状态是否为3（正在派送），若不是则拒绝操作并返回错误提示。校验通过后将status更新为4（已签收）。

服务评价由LogisticsOrderServiceImpl.submitReview()实现。该方法校验订单状态必须为4且speedScore和serviceScore字段必须为null（防止重复评价），校验通过后将两项评分写入订单记录。

前端通过el-dialog弹窗展示评价表单，使用el-rate组件提供五星评分交互。已评价订单显示"已评价"标识，不再展示评价入口。

## 5.6 快递员子系统核心模块的实现

### 5.6.1 任务列表模块

CourierController的getTasks方法通过Shiro获取当前快递员信息后，根据任务类型参数差异化查询：type="pickup"查询status=0的订单（待揽收），type="delivery"查询status IN(2,3)的订单（待派送）。查询结果通过MyBatis-Plus分页返回。

### 5.6.2 轨迹录入模块

CourierController的addTrace方法接收轨迹信息参数和当前快递员对象，调用LogisticsTraceService.addTraceAndNavigate()执行轨迹写入和状态联动（详见5.4节）。快递员的ID、姓名、电话和所属网点ID自动填充到轨迹记录中，无需手动输入。

### 5.6.3 异常上报模块

CourierController的reportException方法将快递员提交的异常类别和描述写入logistics_exception表，同时将对应订单的is_exception字段更新为1。异常记录的初始status为0（待处理），等待管理员跟进。

## 5.7 管理员子系统核心模块的实现

### 5.7.1 全局订单多条件动态搜索

AdminOrderController的searchOrders方法接收OrderQueryParam查询参数对象。在LogisticsOrderServiceImpl中，使用LambdaQueryWrapper的条件判断式拼接方法实现动态SQL效果：每个查询条件的第一个参数为boolean表达式（如StringUtils.hasText(param.getOrderNo())），仅当条件为true时才追加对应的WHERE子句。这种方式支持6个维度的任意组合查询。

```java
public Page<LogisticsOrder> adminOrderSearch(OrderQueryParam param, int pageNum, int pageSize) {
    LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<>();
    if (param != null) {
        wrapper.eq(StringUtils.hasText(param.getOrderNo()),
                   LogisticsOrder::getOrderNo, param.getOrderNo())
               .eq(StringUtils.hasText(param.getSenderPhone()),
                   LogisticsOrder::getSenderPhone, param.getSenderPhone())
               .eq(param.getStatus() != null, LogisticsOrder::getStatus, param.getStatus())
               .eq(param.getIsException() != null,
                   LogisticsOrder::getIsException, param.getIsException())
               .ge(param.getStartTime() != null,
                   LogisticsOrder::getCreateTime, param.getStartTime())
               .le(param.getEndTime() != null,
                   LogisticsOrder::getCreateTime, param.getEndTime());
    }
    wrapper.orderByDesc(LogisticsOrder::getCreateTime);
    return logisticsOrderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
}
```

### 5.7.2 异常处理模块

AdminOrderController的resolveException方法接收异常记录ID和处理结果文本。将logistics_exception表中对应记录的status更新为2（已解决），同时记录处理管理员ID和处理结果。

### 5.7.3 基础数据管理模块

AdminUserController统一提供消费者、快递员和网点三类基础数据的CRUD操作。通过MyBatis-Plus的BaseMapper通用方法实现分页查询（selectPage）、新增（insert）和删除（deleteById）。查询结果均按创建时间倒序排列。新增快递员时需关联所属网点ID，新增网点时需填写经纬度坐标。

### 5.7.4 数据统计看板模块

后端StatisticsServiceImpl的getDashboardData方法通过MyBatis-Plus的selectMaps方法执行两类SQL聚合查询：第一类通过GROUP BY status获取订单状态分布（各状态的订单数量），并将状态码转换为中文描述；第二类通过GROUP BY DATE(create_time)获取近七日货量趋势（每日订单数量）。

前端Dashboard.vue页面顶部以四个玻璃拟态风格统计卡片展示核心指标。下方左侧使用ECharts渲染带渐变面积填充的光滑曲线图展示货量趋势，曲线下方填充从rgba(30,64,175,0.2)到透明的线性渐变色。右侧使用环形饼图展示状态分布，内径55%、外径85%、扇区间3像素白色间距。页面注册resize事件监听器确保图表自适应。

```javascript
trendChart = echarts.init(document.getElementById('trend-chart'))
trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: chartData.trend.dates },
    yAxis: { type: 'value' },
    series: [{
        data: chartData.trend.counts, type: 'line', smooth: 0.4,
        areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(30, 64, 175, 0.2)' },
                { offset: 1, color: 'rgba(30, 64, 175, 0)' }
            ])
        }
    }]
})
```

## 5.8 本章小结

本章详细描述了系统各核心功能模块的设计思路和代码实现过程。在公共服务层面，设计了基于Principal路由的多角色统一认证方案，解决了三张用户表统一登录的工程难题。在消费者子系统中，实现了基于LambdaQueryWrapper的动态条件订单查询和基于高德地图API的物流轨迹可视化展示，创新性地解决了同一数据双模排序的问题。在快递员子系统中，实现了事务保护下的轨迹录入与订单状态原子性联动更新机制，有效保障了系统的数据一致性。在管理员子系统中，实现了多条件动态组合的全局订单搜索和基于ECharts的数据统计看板。各模块的实现均紧扣概要设计方案，代码逻辑清晰，功能运行正确。
