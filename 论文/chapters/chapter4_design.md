# 第四章 系统概要设计

在完成需求分析的基础上，本章进行系统的概要设计工作，包括系统总体架构设计、功能模块划分以及数据库设计。概要设计是连接需求分析与详细实现的关键桥梁，其合理性直接决定了系统的可维护性和可扩展性。

## 4.1 系统总体架构设计

### 4.1.1 架构模式选择

本系统采用B/S（Browser/Server）架构，基于前后端分离的开发模式进行构建。前端应用作为独立的单页面应用（SPA）部署，通过HTTP协议调用后端提供的RESTful API接口获取数据和提交操作请求；后端应用作为API服务独立运行，负责业务逻辑处理、数据持久化和安全控制。

选择B/S架构和前后端分离模式的主要理由包括：第一，用户无需安装客户端软件，通过浏览器即可访问系统，降低了系统的部署和使用门槛；第二，前后端通过标准化的JSON接口通信，前端和后端可以由不同的团队并行开发，互不阻塞，提高了开发效率；第三，前端和后端可以独立部署和升级，前端的界面调整不影响后端逻辑，后端的接口优化不影响前端展示，系统的可维护性更强；第四，同一套后端API可以同时服务于Web端、移动端等多种客户端，为后续的多端扩展预留了接口基础。

### 4.1.2 分层架构设计

系统的整体架构分为五个层次，自上而下依次为表现层、接口层、业务逻辑层、数据访问层和数据存储层。各层之间采用单向依赖的方式，上层依赖下层提供的服务，下层不感知上层的存在，实现了层与层之间的松耦合。

**表现层**（Presentation Layer）由Vue 3单页面应用构成。使用Vite作为构建工具，Element Plus提供UI组件支持，通过Axios HTTP客户端与后端接口进行通信。前端应用通过Vue Router实现页面路由管理和客户端导航守卫，利用Pinia进行全局状态管理（如用户登录信息、角色类型等），并集成高德地图JavaScript API和ECharts分别实现地图可视化和数据图表功能。表现层的职责是将后端返回的数据以合适的形式呈现给用户，并将用户的操作请求转化为API调用发送给后端。

**接口层**（Controller Layer）由Spring Boot的Controller类组成，负责接收前端发送的HTTP请求、进行参数校验、调用业务逻辑层的服务方法、封装响应结果并返回。所有接口统一返回CommonResult<T>格式的JSON数据，包含code（状态码，200表示成功、500表示失败、401表示未认证、403表示无权限）、message（提示信息）和data（业务数据）三个标准字段。接口层不包含复杂的业务逻辑，仅承担请求分发和响应封装的职责。

**业务逻辑层**（Service Layer）由Service接口及其实现类组成，承载系统的核心业务逻辑。本系统的业务逻辑层主要包括AuthService（认证服务）、LogisticsOrderService（订单服务）、LogisticsTraceService（轨迹服务）、LogisticsExceptionService（异常服务）和StatisticsService（统计服务）。业务逻辑层通过Spring的依赖注入（@Autowired）获取数据访问层的Mapper实例，在进行业务规则校验和数据处理后，调用Mapper的方法完成数据库操作。对于需要保证原子性的复合操作（如轨迹录入与状态联动），通过Spring的@Transactional注解实现声明式事务管理。

**数据访问层**（Mapper/DAO Layer）基于MyBatis-Plus框架实现。每个数据库表对应一个Mapper接口，通过继承BaseMapper<T>获得通用CRUD能力。对于复杂查询场景（如统计聚合查询），可通过XML映射文件或@Select注解编写自定义SQL。本系统定义了UserMapper、CourierMapper、AdminMapper、StationMapper、LogisticsOrderMapper、LogisticsTraceMapper和LogisticsExceptionMapper共7个Mapper接口。

**数据存储层**（Database Layer）采用MySQL关系型数据库，存储系统的全部业务数据。数据库名称为logistics_manage，字符集采用utf8mb4以支持中文和特殊字符的存储。

### 4.1.3 安全架构设计

在安全层面，Apache Shiro作为横切关注点（Cross-Cutting Concern）贯穿接口层与业务层。Shiro的过滤链（FilterChain）在HTTP请求到达Controller之前进行拦截，按照预配置的URL匹配规则执行访问控制：

- /auth/**（认证接口）：设置为anon（匿名可访问），允许未登录用户调用登录和登出接口；
- /trace/query/**（公开查询接口）：设置为anon，允许匿名用户通过运单号查询物流轨迹；
- /user/**（消费者接口）：设置为authc（需认证），仅允许已登录用户访问；
- /courier/**（快递员接口）：设置为authc，仅允许已登录用户访问；
- /admin/**（管理员接口）：设置为authc，仅允许已登录用户访问。

在authc规则下，各Controller方法内部进一步通过解析当前Subject的Principal前缀（roleType值），验证请求者的角色是否与接口所属角色匹配，实现了二次的角色级权限校验。

## 4.2 功能模块设计

根据第三章需求分析的结果，本系统划分为四个主要功能子系统，各子系统包含的功能模块如下所述。

### 4.2.1 公共服务模块

公共服务模块为所有用户角色和匿名访问提供基础功能支撑，包括：

- 统一登录认证模块：接收角色类型、用户名和密码，通过AuthService进行多角色路由认证，认证成功后由Shiro建立会话；
- 统一登出模块：销毁当前Shiro会话，清除登录状态；
- 运单号公开查询模块：根据运单号查询订单信息和完整物流轨迹，组装包含时间轴数据和地图坐标数据的OrderDetailVO响应对象。

### 4.2.2 消费者子系统模块

消费者子系统包括以下功能模块：

- 订单列表与状态筛选模块：根据消费者ID和状态类型参数查询订单列表，支持分页；
- 物流轨迹时间轴查询模块：以时间倒序展示物流节点详情；
- 地图轨迹可视化模块：基于高德地图API绘制物流路径Polyline和起终点Marker；
- 签收确认模块：校验订单状态后更新为已签收；
- 服务评价模块：对已签收订单提交速度和服务两项评分。

### 4.2.3 快递员子系统模块

快递员子系统包括以下功能模块：

- 任务列表模块：按揽件（status=0）和派件（status=2,3）两种类型展示待处理任务；
- 轨迹节点录入模块：录入轨迹信息并通过状态机规则联动更新订单状态，全程事务保护；
- 异常上报模块：记录异常信息并标记订单异常状态。

### 4.2.4 管理员子系统模块

管理员子系统包括以下功能模块：

- 全局订单搜索模块：支持运单号、电话、状态、异常标记、时间范围等多条件动态组合查询；
- 异常处理模块：查看异常列表并记录处理结果；
- 用户管理模块：消费者账号的增删查；
- 快递员管理模块：快递员账号的增删查（含网点关联）；
- 网点管理模块：物流网点信息的增删查（含经纬度坐标）；
- 数据统计看板模块：订单状态分布饼图和近七日货量趋势折线图。

## 4.3 数据库设计

### 4.3.1 概念结构设计

概念结构设计采用实体-关系（E-R）模型，对系统中的核心实体及其关联关系进行抽象描述。本系统涉及以下七个核心实体：

（1）消费者（User）：具有用户ID（主键）、登录账号、密码、昵称、手机号、邮箱、头像URL和注册时间等属性。消费者是物流服务的使用者，每个消费者可以关联多个物流订单。

（2）物流网点（Station）：具有网点ID（主键）、网点名称、省份、城市、区县、详细地址、经度、纬度、负责人姓名和联系电话等属性。物流网点是物流网络中的物理节点，快递员隶属于网点。

（3）快递员（Courier）：具有快递员ID（主键）、工号（登录账号）、密码、真实姓名、联系电话、所属网点ID（外键）、在职状态和创建时间等属性。每个快递员隶属于一个物流网点。

（4）管理员（Admin）：具有管理员ID（主键）、登录账号、密码、角色名称和创建时间等属性。管理员负责系统的全局管理。

（5）物流订单（LogisticsOrder）：具有订单ID（主键）、运单号（唯一索引）、下单消费者ID（外键）、发件人姓名、发件人电话、发件人地址、收件人姓名、收件人电话、收件人地址、物品名称、物品重量、备注、订单状态（0-4）、异常标记（0/1）、速度评分、服务评分、创建时间和更新时间等属性。物流订单是系统的核心业务实体。

（6）物流轨迹（LogisticsTrace）：具有轨迹ID（主键）、运单号（外键）、动作类型、节点描述、操作网点ID、操作员ID、操作员姓名、操作员电话、经度、纬度和发生时间等属性。每条轨迹记录对应一次物流操作事件。

（7）异常记录（LogisticsException）：具有异常ID（主键）、运单号（外键）、上报快递员ID（外键）、异常类别、异常描述、处理状态（0-2）、处理管理员ID、处理结果、创建时间和更新时间等属性。

实体间的主要关系包括：

- 消费者与物流订单：一对多关系（1:N），一个消费者可以拥有多个物流订单；
- 物流订单与物流轨迹：一对多关系（1:N），一个物流订单可以包含多条轨迹记录；
- 物流订单与异常记录：一对多关系（1:N），一个物流订单可以关联多条异常记录；
- 物流网点与快递员：一对多关系（1:N），一个网点可以有多名快递员。

### 4.3.2 逻辑结构设计

在概念结构设计的基础上，将E-R模型转化为关系数据库的物理表结构。本系统共设计7张核心数据表，以下分别对各表的字段结构进行详细说明。

**表4-1 消费者表（user）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | varchar(50) | NOT NULL, UNIQUE | 登录账号 |
| password | varchar(100) | NOT NULL | 登录密码 |
| nickname | varchar(50) | | 昵称 |
| phone | varchar(20) | | 手机号码 |
| email | varchar(100) | | 电子邮箱 |
| avatar | varchar(255) | | 头像URL |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 注册时间 |

**表4-2 物流网点表（station）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 网点ID |
| station_name | varchar(100) | NOT NULL | 网点名称 |
| province | varchar(50) | | 省份 |
| city | varchar(50) | | 城市 |
| district | varchar(50) | | 区县 |
| address | varchar(200) | | 详细地址 |
| lng | decimal(10,6) | | 经度 |
| lat | decimal(10,6) | | 纬度 |
| contact_person | varchar(50) | | 负责人 |
| contact_phone | varchar(20) | | 联系电话 |

**表4-3 快递员表（courier）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 快递员ID |
| username | varchar(50) | NOT NULL, UNIQUE | 工号/登录账号 |
| password | varchar(100) | NOT NULL | 登录密码 |
| real_name | varchar(50) | | 真实姓名 |
| phone | varchar(20) | | 联系电话 |
| station_id | bigint | FOREIGN KEY → station(id) | 所属网点ID |
| status | tinyint | DEFAULT 1 | 在职状态(1在职/0离职) |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**表4-4 管理员表（admin）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 管理员ID |
| username | varchar(50) | NOT NULL, UNIQUE | 登录账号 |
| password | varchar(100) | NOT NULL | 登录密码 |
| role_name | varchar(50) | | 角色名称 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**表4-5 物流订单表（logistics_order）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 订单ID |
| order_no | varchar(50) | NOT NULL, UNIQUE INDEX | 运单号 |
| user_id | bigint | INDEX | 下单消费者ID |
| sender_name | varchar(50) | | 发件人姓名 |
| sender_phone | varchar(20) | | 发件人电话 |
| sender_address | varchar(200) | | 发件人地址 |
| receiver_name | varchar(50) | | 收件人姓名 |
| receiver_phone | varchar(20) | INDEX | 收件人电话 |
| receiver_address | varchar(200) | | 收件人地址 |
| goods_name | varchar(100) | | 物品名称 |
| goods_weight | decimal(8,2) | | 物品重量(kg) |
| remark | varchar(500) | | 备注 |
| status | tinyint | DEFAULT 0 | 状态(0待发货/1已揽收/2运输中/3派送中/4已签收) |
| is_exception | tinyint | DEFAULT 0 | 异常标记(0正常/1异常) |
| speed_score | tinyint | | 速度评分(1-5) |
| service_score | tinyint | | 服务评分(1-5) |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

物流订单表是系统的核心业务表，status字段定义了五种状态值形成完整的订单生命周期状态机。order_no字段设置唯一索引以保证运单号的全局唯一性，user_id和receiver_phone字段建立普通索引以加速消费者订单查询和收件人电话搜索场景。

**表4-6 物流轨迹表（logistics_trace）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 轨迹ID |
| order_no | varchar(50) | NOT NULL | 关联运单号 |
| action_type | varchar(50) | | 动作类型(揽收/入库/出库/到达/派送/签收/异常) |
| node_desc | varchar(500) | | 节点描述 |
| station_id | bigint | | 操作网点ID |
| operator_id | bigint | | 操作员ID |
| operator_name | varchar(50) | | 操作员姓名 |
| operator_phone | varchar(20) | | 操作员电话 |
| current_lng | decimal(10,6) | | 当前经度 |
| current_lat | decimal(10,6) | | 当前纬度 |
| happen_time | datetime | | 发生时间 |

| 索引名 | 字段 | 说明 |
|--------|------|------|
| idx_order_time | order_no, happen_time DESC | 复合索引，优化按运单号查询并按时间倒序排列的核心场景 |

物流轨迹表的复合索引idx_order_time是专门针对物流查询场景设计的：系统最频繁的查询操作是"根据运单号查询该订单的全部轨迹并按时间倒序排列"，该复合索引能够使数据库引擎在一次索引扫描中同时完成条件匹配和排序操作，避免了额外的文件排序（filesort）开销。

**表4-7 异常记录表（logistics_exception）**

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 异常ID |
| order_no | varchar(50) | NOT NULL | 关联运单号 |
| courier_id | bigint | | 上报快递员ID |
| exception_type | varchar(50) | | 异常类别 |
| description | varchar(500) | | 异常描述 |
| status | tinyint | DEFAULT 0 | 处理状态(0待处理/1处理中/2已解决) |
| handler_id | bigint | | 处理管理员ID |
| handle_result | varchar(500) | | 处理结果 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

## 4.4 接口规范设计

### 4.4.1 统一响应格式

本系统所有RESTful API接口均采用统一的响应数据格式CommonResult<T>，其JSON结构如下：

```json
{
    "code": 200,
    "message": "操作成功",
    "data": { }
}
```

其中code字段为整型状态码，200表示请求处理成功，500表示服务端处理失败，401表示用户未认证（未登录），403表示用户无访问权限。message字段为字符串类型的提示信息，用于向前端传递操作结果的文字描述。data字段为泛型数据载体，承载各接口返回的具体业务数据，类型由各接口自行定义。

### 4.4.2 核心接口清单

系统的主要API接口按功能模块划分如下：

| 模块 | 接口路径 | HTTP方法 | 说明 |
|------|----------|----------|------|
| 认证 | /auth/login | POST | 统一登录 |
| 认证 | /auth/logout | POST | 统一登出 |
| 公开查询 | /trace/query/{orderNo} | GET | 运单号轨迹查询 |
| 消费者 | /user/orders | GET | 我的订单列表 |
| 消费者 | /user/orders/{orderNo}/confirm | POST | 确认签收 |
| 消费者 | /user/orders/{orderNo}/review | POST | 提交评价 |
| 快递员 | /courier/tasks | GET | 任务列表 |
| 快递员 | /courier/trace | POST | 录入轨迹 |
| 快递员 | /courier/exception | POST | 上报异常 |
| 管理员 | /admin/orders | GET | 全局订单搜索 |
| 管理员 | /admin/exceptions | GET | 异常列表 |
| 管理员 | /admin/exceptions/{id}/resolve | POST | 处理异常 |
| 管理员 | /admin/dashboard | GET | 统计数据 |
| 管理员 | /admin/users | GET/POST/DELETE | 消费者管理 |
| 管理员 | /admin/couriers | GET/POST/DELETE | 快递员管理 |
| 管理员 | /admin/stations | GET/POST/DELETE | 网点管理 |

## 4.5 本章小结

本章完成了系统的概要设计工作。在架构层面，采用了B/S前后端分离的五层架构模式，明确了各层的职责边界和依赖关系，并设计了基于Apache Shiro的URL级安全过滤策略。在功能模块层面，将系统划分为公共服务模块、消费者子系统、快递员子系统和管理员子系统四大模块。在数据库层面，通过E-R模型分析了7个核心实体及其关联关系，设计了完整的物理表结构，重点阐述了订单表的状态码定义、轨迹表的复合索引优化策略和异常记录表的状态流转设计。在接口层面，定义了统一的响应格式规范和核心接口清单。上述设计成果为下一章的详细设计与代码实现奠定了坚实基础。
