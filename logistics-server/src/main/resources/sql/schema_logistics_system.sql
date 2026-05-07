-- 电商行业订单物流跟踪系统 数据库核心结构设计
-- 执行本脚本可直接创建所需的数据库及所有核心表

CREATE DATABASE IF NOT EXISTS `logistics_manage` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `logistics_manage`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 消费者表 (User)
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(100) NOT NULL COMMENT '登录密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '用户昵称',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号码',
  `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费者表';

-- ----------------------------
-- 2. 物流网点表 (Station)
-- ----------------------------
DROP TABLE IF EXISTS `station`;
CREATE TABLE `station` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `station_name` varchar(100) NOT NULL COMMENT '网点名称',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区/县',
  `address` varchar(255) NOT NULL COMMENT '详细地址',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度，用于地图显示',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度，用于地图显示',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '负责人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流网点表';

-- ----------------------------
-- 3. 配送员/从业人员表 (Courier)
-- ----------------------------
DROP TABLE IF EXISTS `courier`;
CREATE TABLE `courier` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '工号/账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `station_id` bigint(20) DEFAULT NULL COMMENT '所属网点ID',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1:正常 0:停用',
  `service_region` varchar(100) DEFAULT NULL COMMENT '负责片区关键字',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '入职/创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_station_id` (`station_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流从业人员(配送员)表';

-- ----------------------------
-- 4. 系统管理员表 (Admin)
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role_name` varchar(50) DEFAULT '超级管理员' COMMENT '角色名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员表';

-- ----------------------------
-- 5. 寄件订单主表 (Logistics Order)
-- ----------------------------
DROP TABLE IF EXISTS `logistics_order`;
CREATE TABLE `logistics_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '运单号，全局唯一',
  `routing_code` varchar(50) DEFAULT NULL COMMENT '三段码',
  `user_id` bigint(20) NOT NULL COMMENT '下单消费者ID',
  
  -- 发件人信息
  `sender_name` varchar(50) NOT NULL COMMENT '发件人姓名',
  `sender_phone` varchar(20) NOT NULL COMMENT '发件人电话',
  `sender_address` varchar(255) NOT NULL COMMENT '发件人地址',
  
  -- 收件人信息
  `receiver_name` varchar(50) NOT NULL COMMENT '收件人姓名',
  `receiver_phone` varchar(20) NOT NULL COMMENT '收件人电话',
  `receiver_province` varchar(50) DEFAULT NULL COMMENT '收件省份',
  `receiver_city` varchar(50) DEFAULT NULL COMMENT '收件城市',
  `receiver_address` varchar(255) NOT NULL COMMENT '收件详细地址',
  
  -- 物品详情
  `goods_name` varchar(100) NOT NULL COMMENT '物品名称',
  `weight` decimal(8,2) DEFAULT '0.00' COMMENT '重量(kg)',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  
  -- 核心状态与流转
  `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '核心状态(0:待发货, 1:已揽收, 2:运输中, 3:正在派送, 4:已签收)',
  `is_exception` tinyint(1) DEFAULT '0' COMMENT '是否发生异常(0:正常, 1:有异常)',
  `is_auto_assign` tinyint(1) DEFAULT '1' COMMENT '是否系统自动调度',
  `courier_id` bigint(20) DEFAULT NULL COMMENT '绑定的快递员ID',
  
  -- 工业级扩展字段 (计费、时效、签收)
  `delivery_type` varchar(50) DEFAULT '经济件' COMMENT '物流产品类型',
  `volume` decimal(8,2) DEFAULT NULL COMMENT '体积(m3)',
  `freight_fee` decimal(10,2) DEFAULT '0.00' COMMENT '预估运费',
  `payment_method` varchar(50) DEFAULT '在线支付' COMMENT '支付方式',
  `payment_status` tinyint(4) DEFAULT '0' COMMENT '支付状态(0未付 1已付)',
  `sign_type` varchar(50) DEFAULT NULL COMMENT '签收方式',
  `sign_image_url` varchar(255) DEFAULT NULL COMMENT '签收凭证/图片',
  
  -- 评价信息
  `score_speed` tinyint(4) DEFAULT NULL COMMENT '物流速度打分(1-5星)',
  `score_service` tinyint(4) DEFAULT NULL COMMENT '服务态度打分(1-5星)',
  `review_content` varchar(500) DEFAULT NULL COMMENT '详细评价内容',
  
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '系统下单时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近状态更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_receiver_phone` (`receiver_phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寄件订单主表(全量商品订单)';

-- ----------------------------
-- 6. 物流轨迹表 (Logistics Trace)
-- ----------------------------
DROP TABLE IF EXISTS `logistics_trace`;
CREATE TABLE `logistics_trace` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '对应运单号',
  
  -- 节点动作分类
  `action_type` varchar(20) NOT NULL COMMENT '业务动作类型(揽收/入库/出库/到达站点/派送中/已签收/异常)',
  `node_desc` varchar(255) NOT NULL COMMENT '节点核心业务描述',
  `carrier_vehicle` varchar(50) DEFAULT NULL COMMENT '承运车辆车牌号',
  
  -- 操作人与地点
  `station_id` bigint(20) DEFAULT NULL COMMENT '操作涉及的物流网点ID',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '录入动作的快递员/操作员工号',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作员真实姓名',
  `operator_phone` varchar(20) DEFAULT NULL COMMENT '操作员联系电话',
  
  -- 地图打点记录
  `current_lng` decimal(10,6) DEFAULT NULL COMMENT '时刻经度',
  `current_lat` decimal(10,6) DEFAULT NULL COMMENT '时刻纬度',
  
  `happen_time` datetime NOT NULL COMMENT '扫码/业务实际发生时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '系统自动记录写入时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_no_time` (`order_no`, `happen_time` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流流转轨迹明细记录表';

-- ----------------------------
-- 7. 异常上报记录表 (Exception Report)
-- ----------------------------
DROP TABLE IF EXISTS `logistics_exception`;
CREATE TABLE `logistics_exception` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '涉及异常的运单号',
  `courier_id` bigint(20) NOT NULL COMMENT '上报的快递员ID',
  `exception_type` varchar(50) NOT NULL COMMENT '异常类别(如：包裹破损/电话空号联系不上/丢件等)',
  `description` varchar(500) DEFAULT NULL COMMENT '异常详细情况文本说明',
  `image_url` varchar(255) DEFAULT NULL COMMENT '异常证据图片',
  `status` tinyint(1) DEFAULT '0' COMMENT '处理进度(0:系统待处理, 1:人工干预处理中, 2:已彻底解决)',
  `handler_id` bigint(20) DEFAULT NULL COMMENT '负责处理此异常的后台管理员ID',
  `handle_result` varchar(255) DEFAULT NULL COMMENT '干预处理结果反馈',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近干预时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运单异常上报及干预记录表';

-- ----------------------------
-- 插入初始默认测试账号数据 
-- ----------------------------
INSERT INTO `admin` (`username`, `password`, `role_name`) VALUES ('admin', '123456', '系统管理员');
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `email`) VALUES ('user', '123456', '演示客户', '13800138000', 'demo@example.com');
INSERT INTO `station` (`id`, `station_name`, `province`, `city`, `district`, `address`, `longitude`, `latitude`) VALUES (1, '上海中央分拨中心', '上海市', '上海市', '静安区', '静安路100号', 121.4737, 31.2304);
INSERT INTO `station` (`id`, `station_name`, `province`, `city`, `district`, `address`, `longitude`, `latitude`) VALUES (2, '北京海淀集散站', '北京市', '北京市', '海淀区', '中关村北路20号', 116.3314, 39.9950);
INSERT INTO `courier` (`username`, `password`, `real_name`, `phone`, `station_id`, `service_region`) VALUES ('courier', '123456', '王小二', '13911112222', 1, '朝阳');
INSERT INTO `courier` (`username`, `password`, `real_name`, `phone`, `station_id`, `service_region`) VALUES ('courier2', '123456', '李大锤', '13900001111', 2, '海淀');

-- ----------------------------
-- 增加模拟运单：LS202403001 (已签收)
-- ----------------------------
INSERT INTO `logistics_order` (`order_no`, `user_id`, `sender_name`, `sender_phone`, `sender_address`, `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_address`, `goods_name`, `weight`, `status`, `score_speed`, `score_service`, `courier_id`) 
VALUES ('LS202403001', 1, '杭州服饰有限公司', '0571-88889999', '浙江省杭州市上城区XX街', '演示客户', '13800138000', '上海', '上海', '静安区广场路1号', '春夏新款卫衣', 1.50, 4, 5, 5, 1);

INSERT INTO `logistics_trace` (`order_no`, `action_type`, `node_desc`, `station_id`, `operator_name`, `current_lng`, `current_lat`, `happen_time`) VALUES 
('LS202403001', '揽收', '包裹已由【杭州上城网点】揽收成功', 1, '揽收小哥', 120.21, 30.25, '2024-03-01 10:00:00'),
('LS202403001', '到达站点', '包裹到达【杭州分拨中心】', 1, '系统自动', 120.23, 30.27, '2024-03-01 14:00:00'),
('LS202403001', '出库', '包裹从【杭州分拨中心】发出，前往【上海中央分拨中心】', 1, '调度员A', 120.50, 30.80, '2024-03-01 22:00:00'),
('LS202403001', '到达站点', '包裹已进入【上海中央分拨中心】', 1, '系统自动', 121.40, 31.15, '2024-03-02 04:00:00'),
('LS202403001', '派送中', '【上海静安网点】快递员 王小二 正在派送中，请保持电话畅通', 1, '王小二', 121.46, 31.22, '2024-03-02 09:30:00'),
('LS202403001', '已签收', '包裹已签收，签收人：本人签收', 1, '王小二', 121.47, 31.23, '2024-03-02 11:15:00');

-- ----------------------------
-- 增加模拟运单：LS202403002 (异常处理中)
-- ----------------------------
INSERT INTO `logistics_order` (`order_no`, `user_id`, `sender_name`, `sender_phone`, `sender_address`, `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_address`, `goods_name`, `weight`, `status`, `is_exception`, `courier_id`) 
VALUES ('LS202403002', 1, '北京电子数码城', '010-66667777', '北京市朝阳区XX大厦', '演示客户', '13800138000', '上海', '上海', '静安区广场路1号', '新款智能手机', 0.80, 2, 1, 1);

-- ----------------------------
-- 增加模拟运单：LS202403003 (待抢单)
-- ----------------------------
INSERT INTO `logistics_order` (`order_no`, `user_id`, `sender_name`, `sender_phone`, `sender_address`, `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_address`, `goods_name`, `weight`, `status`, `courier_id`) 
VALUES ('LS202403003', 1, '测试用户', '13811112222', '上海市浦东新区张江高科', '王大锤', '13922223333', '北京', '北京市', '朝阳区', '机械键盘', 1.2, 0, NULL);

INSERT INTO `logistics_trace` (`order_no`, `action_type`, `node_desc`, `station_id`, `operator_name`, `current_lng`, `current_lat`, `happen_time`) VALUES 
('LS202403002', '揽收', '包裹已在【北京朝阳网点】完成揽收', 2, '北京揽收员', 116.48, 39.95, '2024-03-03 09:00:00'),
('LS202403002', '到达站点', '包裹已到达【北京海淀集散站】', 2, '系统', 116.33, 40.00, '2024-03-03 13:00:00'),
('LS202403002', '异常', '【异常报备】检测到外包装由于天气原因发生轻微潮湿，正在进行二次加固', 2, '安检组长', 116.34, 40.01, '2024-03-03 15:30:00');

INSERT INTO `logistics_exception` (`order_no`, `courier_id`, `exception_type`, `description`, `status`) 
VALUES ('LS202403002', 1, '包装受损', '分拨过程中受连阴雨影响，外层纸箱受潮，急需更换纸箱并加固。', 1);

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 8. 运单异常工单表 (Exception Ticket)
-- ----------------------------
DROP TABLE IF EXISTS `logistics_exception_ticket`;
CREATE TABLE `logistics_exception_ticket` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '工单ID',
  `order_no` varchar(64) NOT NULL COMMENT '关联运单号',
  `reporter_id` bigint(20) NOT NULL COMMENT '上报人ID (快递员/网点操作员)',
  `reporter_name` varchar(64) DEFAULT NULL COMMENT '上报人姓名',
  `exception_type` varchar(32) NOT NULL COMMENT '异常类型 (破损, 丢件, 客户拒收, 交通延误, 其他)',
  `description` varchar(500) NOT NULL COMMENT '现场情况描述',
  `photo_url` varchar(255) DEFAULT NULL COMMENT '现场照片链接',
  `status` int(11) NOT NULL DEFAULT '0' COMMENT '状态: 0-待审核, 1-处理中, 2-已解决, 3-已驳回',
  `audit_remark` varchar(255) DEFAULT NULL COMMENT '管理员审核备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流异常工单表';

-- ----------------------------
-- 9. 用户地址簿表 (Logistics Address)
-- ----------------------------
DROP TABLE IF EXISTS `logistics_address`;
CREATE TABLE `logistics_address` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
  `contact_name` varchar(64) NOT NULL COMMENT '联系人姓名',
  `phone` varchar(32) NOT NULL COMMENT '联系电话',
  `province` varchar(64) NOT NULL COMMENT '省份',
  `city` varchar(64) NOT NULL COMMENT '城市',
  `detail_address` varchar(255) NOT NULL COMMENT '详细地址',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址簿';


-- 初始化全国核心枢纽网点 (基于轴辐式网络模拟)
INSERT INTO `station` (`station_name`, `city`, `address`, `longitude`, `latitude`) VALUES 
('北京顺义航空分拨中心', '北京', '华北区核心航空枢纽', 116.40, 39.90),
('天津港集装箱物流中心', '天津', '北方最大综合性港口枢纽', 117.20, 39.08),
('上海青浦全自动分拨中心', '上海', '长三角自动化分拣核心', 121.47, 31.23),
('广州白云综合分拨中心', '广州', '珠三角跨境电商物流枢纽', 113.26, 23.13),
('深圳宝安智慧物流园', '深圳', '大湾区高新产品出口基地', 114.06, 22.54),
('武汉东西湖智慧分拨中心', '武汉', '九省通衢中部物流枢纽', 114.31, 30.59),
('成都双流航空物流园', '成都', '西南地区核心航空节点', 104.06, 30.66),
('重庆团结村铁路物流基地', '重庆', '西部陆海新通道起点', 106.55, 29.56),
('郑州新郑航空货运枢纽', '郑州', '中原经济区物流交换中心', 113.65, 34.76),
('西安国际港务区分拨中心', '西安', '西北地区陆路贸易通道', 108.94, 34.34),
('杭州下沙智慧跨境园', '杭州', '菜鸟网络全球物流核心', 120.15, 30.28),
('南京龙潭港物流园区', '南京', '江苏省核心水陆联运枢纽', 118.78, 32.04),
('合肥经开智慧物流园', '合肥', '安徽核心工业物流节点', 117.28, 31.86),
('济南盖世国际物流园', '济南', '山东半岛中转核心', 117.00, 36.65),
('青岛港自动化码头中心', '青岛', '北方外贸集装箱枢纽', 120.38, 36.07),
('沈阳浑南陆港物流中心', '沈阳', '东北地区重工业物资枢纽', 123.43, 41.80),
('大连金普新区港口枢纽', '大连', '东北亚国际航运中心', 121.62, 38.91),
('长春兴隆综合保税区', '长春', '东北核心汽车物流基地', 125.32, 43.89),
('哈尔滨龙运物流中心', '哈尔滨', '对俄贸易物流前沿', 126.63, 45.75),
('福州江阴港城物流区', '福州', '福建核心物流交换点', 119.30, 26.08),
('厦门海沧跨境电商园', '厦门', '东南沿海重要外贸节点', 118.11, 24.48),
('南昌向塘铁路物流基地', '南昌', '赣江流域重要货运枢纽', 115.86, 28.68),
('长沙黄花航空物流中心', '长沙', '中南地区物流交换节点', 112.98, 28.19),
('南宁国际铁路港枢纽', '南宁', '面向东盟的物流通道', 108.33, 22.82),
('海口江东新区分拨中心', '海口', '海南自贸港物流引擎', 110.35, 20.02),
('贵阳龙里智慧快递园', '贵阳', '西南大数据物流调度中心', 106.63, 26.65),
('昆明长水航空物流园', '昆明', '面向东南亚的门户枢纽', 102.71, 25.04),
('兰州中川空港物流园', '兰州', '丝绸之路经济带物流枢纽', 103.83, 36.06),
('西宁朝阳物资分拨中心', '西宁', '青藏高原物资集散中心', 101.78, 36.62),
('银川望远智慧物流园', '银川', '宁夏地区核心分拨点', 106.27, 38.47),
('乌鲁木齐陆港区枢纽', '乌鲁木齐', '中欧班列西行出发站', 87.62, 43.79),
('石家庄内陆港中心', '石家庄', '冀中地区重要物资中心', 114.48, 38.03),
('太原传化智慧公路港', '太原', '晋商核心货运节点', 112.55, 37.87),
('呼和浩特综合保税区', '呼和浩特', '蒙西地区核心商贸点', 111.67, 40.82),
('宁波梅山保税港枢纽', '宁波', '全球最大港口群核心节点', 121.55, 29.88),
('无锡硕放航空分拨区', '无锡', '苏南快递包裹交换中心', 120.30, 31.57);
