package com.logistics.vo;

import com.logistics.entity.LogisticsTrace;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情 + 物流时间轴 VO（物流追踪核心响应对象）
 */
@Data
public class OrderDetailVO {

    // ---- 订单基本信息 ----
    private String orderNo;
    private String routingCode;
    private String goodsName;
    private BigDecimal weight;
    private String senderName;
    /** 收件人（脱敏：张**） */
    private String receiverName;
    private String receiverCity;
    private String receiverProvince;

    // ---- 工业级属性 ----
    private String deliveryType;
    private BigDecimal volume;
    private BigDecimal freightFee;
    private String paymentMethod;
    private Integer paymentStatus;
    private String signType;
    private String signImageUrl;

    /**
     * 当前状态:
     * 0-待发货, 1-已揽收, 2-运输中, 3-正在派送, 4-已签收
     */
    private Integer status;
    private String statusDesc;
    private Boolean isException;
    private LocalDateTime createTime;

    // ---- 评价字段（已签收后可用）----
    /** 速度评分 1-5 */
    private Integer scoreSpeed;
    /** 服务评分 1-5 */
    private Integer scoreService;

    // ---- 物流轨迹列表（时间轴核心）----
    /** 按时间倒序排列的轨迹节点列表 */
    private List<LogisticsTrace> traces;

    // ---- 地图专用坐标列表（按时间正序，供前端直接连线）----
    /**
     * 经纬度坐标数组（时间正序），前端直接传入高德/百度地图 Polyline:
     * [{"lng":116.39,"lat":39.90}, {"lng":116.40,"lat":39.91}, ...]
     */
    private List<MapPoint> mapPoints;

    // ---- 状态工具 ----
    public static String resolveStatusDesc(Integer status) {
        if (status == null) return "未知状态";
        switch (status) {
            case 0: return "待发货";
            case 1: return "已揽收";
            case 2: return "运输中";
            case 3: return "正在派送";
            case 4: return "已签收";
            default: return "未知状态";
        }
    }

    /**
     * 地图坐标点（内部类）
     */
    @Data
    public static class MapPoint {
        private BigDecimal lng;
        private BigDecimal lat;
        private String actionType;
        private String nodeDesc;

        public MapPoint(BigDecimal lng, BigDecimal lat, String actionType, String nodeDesc) {
            this.lng = lng;
            this.lat = lat;
            this.actionType = actionType;
            this.nodeDesc = nodeDesc;
        }
    }
}
