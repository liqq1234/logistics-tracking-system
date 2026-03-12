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
  
  -- 评价信息
  `score_speed` tinyint(4) DEFAULT NULL COMMENT '物流速度打分(1-5星)',
  `score_service` tinyint(4) DEFAULT NULL COMMENT '服务态度打分(1-5星)',
  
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
-- ----------------------------
-- 插入初始默认测试账号数据 
-- ----------------------------
INSERT INTO `admin` (`username`, `password`, `role_name`) VALUES ('admin', '123456', '系统管理员');
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `email`) VALUES ('user', '123456', '演示客户', '13800138000', 'demo@example.com');
INSERT INTO `station` (`id`, `station_name`, `province`, `city`, `district`, `address`, `longitude`, `latitude`) VALUES (1, '上海中央分拨中心', '上海市', '上海市', '静安区', '静安路100号', 121.4737, 31.2304);
INSERT INTO `station` (`id`, `station_name`, `province`, `city`, `district`, `address`, `longitude`, `latitude`) VALUES (2, '北京海淀集散站', '北京市', '北京市', '海淀区', '中关村北路20号', 116.3314, 39.9950);
INSERT INTO `courier` (`username`, `password`, `real_name`, `phone`, `station_id`) VALUES ('courier', '123456', '王小二', '13911112222', 1);

-- ----------------------------
-- 增加模拟运单：LS202403001 (已签收)
-- ----------------------------
INSERT INTO `logistics_order` (`order_no`, `user_id`, `sender_name`, `sender_phone`, `sender_address`, `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_address`, `goods_name`, `weight`, `status`, `score_speed`, `score_service`) 
VALUES ('LS202403001', 1, '杭州服饰有限公司', '0571-88889999', '浙江省杭州市上城区XX街', '演示客户', '13800138000', '上海', '上海', '静安区广场路1号', '春夏新款卫衣', 1.50, 4, 5, 5);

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
INSERT INTO `logistics_order` (`order_no`, `user_id`, `sender_name`, `sender_phone`, `sender_address`, `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_address`, `goods_name`, `weight`, `status`, `is_exception`) 
VALUES ('LS202403002', 1, '北京电子数码城', '010-66667777', '北京市朝阳区XX大厦', '演示客户', '13800138000', '上海', '上海', '静安区广场路1号', '新款智能手机', 0.80, 2, 1);

INSERT INTO `logistics_trace` (`order_no`, `action_type`, `node_desc`, `station_id`, `operator_name`, `current_lng`, `current_lat`, `happen_time`) VALUES 
('LS202403002', '揽收', '包裹已在【北京朝阳网点】完成揽收', 2, '北京揽收员', 116.48, 39.95, '2024-03-03 09:00:00'),
('LS202403002', '到达站点', '包裹已到达【北京海淀集散站】', 2, '系统', 116.33, 40.00, '2024-03-03 13:00:00'),
('LS202403002', '异常', '【异常报备】检测到外包装由于天气原因发生轻微潮湿，正在进行二次加固', 2, '安检组长', 116.34, 40.01, '2024-03-03 15:30:00');

INSERT INTO `logistics_exception` (`order_no`, `courier_id`, `exception_type`, `description`, `status`) 
VALUES ('LS202403002', 1, '包装受损', '分拨过程中受连阴雨影响，外层纸箱受潮，急需更换纸箱并加固。', 1);

SET FOREIGN_KEY_CHECKS = 1;
