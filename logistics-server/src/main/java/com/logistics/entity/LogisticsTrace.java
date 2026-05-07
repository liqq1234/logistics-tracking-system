package com.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物流流转轨迹明细 (LogisticsTrace)
 */
@Data
@TableName("logistics_trace")
public class LogisticsTrace implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderNo;

    // 动作类型 (揽收/入库/出库/到达站点/派送中/已签收/异常)
    private String actionType;
    private String nodeDesc;
    private String carrierVehicle;

    // 操作背景
    private Long stationId;
    private Long operatorId;
    private String operatorName;
    private String operatorPhone;

    // 地图打点 (地图展示核心字段)
    private BigDecimal currentLng;
    private BigDecimal currentLat;

    private LocalDateTime happenTime;
    private LocalDateTime createTime;
}
