package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 快递员录入物流轨道请求
 */
@Data
public class TraceLogRequest {

    @NotBlank(message = "运单号不能为空")
    private String orderNo;

    /**
     * 动作类型: 已揽收 / 站点入库 / 运输中 / 发往下一站 / 正在派送 / 用户已签收
     */
    @NotBlank(message = "动作类型不能为空")
    private String actionType;

    /**
     * 节点详细描述，例如：[北京市] 快递已到达朝阳区某某站点
     */
    @NotBlank(message = "节点描述不能为空")
    private String nodeDesc;

    /**
     * 经度（地图连线用）
     */
    private BigDecimal lng;

    /**
     * 纬度（地图连线用）
     */
    private BigDecimal lat;

    /**
     * 承运车辆车牌号（仅在运输/发往下一站时传递）
     */
    private String carrierVehicle;
}
