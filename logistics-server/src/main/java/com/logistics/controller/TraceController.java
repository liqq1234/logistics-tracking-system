package com.logistics.controller;

import com.logistics.common.api.CommonResult;
import com.logistics.entity.LogisticsOrder;
import com.logistics.entity.LogisticsTrace;
import com.logistics.service.LogisticsOrderService;
import com.logistics.service.LogisticsTraceService;
import com.logistics.service.AutoTransitService;
import com.logistics.vo.OrderDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物流轨迹控制器（核心查询接口，公开访问，无需登录）
 */
@RestController
@RequestMapping("/api/trace")
public class TraceController {

    @Autowired
    private LogisticsOrderService logisticsOrderService;

    @Autowired
    private LogisticsTraceService logisticsTraceService;

    @Autowired
    private AutoTransitService autoTransitService;

    /**
     * 获取全网 36 个核心枢纽字典列表
     */
    @GetMapping("/hubs")
    public CommonResult<List<AutoTransitService.HubData>> getHubs() {
        return CommonResult.success(autoTransitService.getAllHubs());
    }

    /**
     * 根据运单号查询完整物流时间轴（含地图坐标）
     * GET /api/trace/query/{orderNo}
     */
    @GetMapping("/query/{orderNo}")
    public CommonResult<OrderDetailVO> queryTrace(@PathVariable String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            return CommonResult.failed("运单号不能为空");
        }

        // 1. 查询订单基本信息
        LogisticsOrder order = logisticsOrderService.getByOrderNo(orderNo);
        if (order == null) {
            return CommonResult.failed("未找到运单号 [" + orderNo + "] 对应的订单，请检查运单号是否正确");
        }

        // 2. 查询轨迹列表（倒序 — 用于时间轴展示）
        List<LogisticsTrace> traces = logisticsTraceService.listByOrderNo(orderNo);

        // 3. 组装地图坐标数组（正序 — 前端高德/百度地图直接连线用）
        List<OrderDetailVO.MapPoint> mapPoints = traces.stream()
                .filter(t -> t.getCurrentLng() != null && t.getCurrentLat() != null)
                .sorted((a, b) -> {
                    if (a.getHappenTime() == null) return -1;
                    if (b.getHappenTime() == null) return 1;
                    return a.getHappenTime().compareTo(b.getHappenTime()); // 正序
                })
                .map(t -> new OrderDetailVO.MapPoint(t.getCurrentLng(), t.getCurrentLat(), t.getActionType(), t.getNodeDesc()))
                .collect(Collectors.toList());

        // 4. 组装响应 VO
        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setRoutingCode(order.getRoutingCode());
        vo.setGoodsName(order.getGoodsName());
        vo.setWeight(order.getWeight());
        vo.setSenderName(order.getSenderName());
        vo.setReceiverName(maskName(order.getReceiverName()));
        vo.setReceiverCity(order.getReceiverCity());
        vo.setReceiverProvince(order.getReceiverProvince());

        // 新增工业级字段映射
        vo.setDeliveryType(order.getDeliveryType());
        vo.setVolume(order.getVolume());
        vo.setFreightFee(order.getFreightFee());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentStatus(order.getPaymentStatus());
        vo.setSignType(order.getSignType());
        vo.setSignImageUrl(order.getSignImageUrl());

        vo.setStatus(order.getStatus());
        vo.setStatusDesc(OrderDetailVO.resolveStatusDesc(order.getStatus()));
        vo.setIsException(order.getIsException());
        vo.setCreateTime(order.getCreateTime());
        vo.setScoreSpeed(order.getScoreSpeed());
        vo.setScoreService(order.getScoreService());
        vo.setTraces(traces);
        vo.setMapPoints(mapPoints.isEmpty() ? new ArrayList<>() : mapPoints);

        return CommonResult.success(vo);
    }

    /**
     * 获取订单的预设路线节点（用于前端演示同步）
     */
    @GetMapping("/route-path/{orderNo}")
    public CommonResult<List<AutoTransitService.RouteNode>> getRoutePath(@PathVariable String orderNo) {
        LogisticsOrder order = logisticsOrderService.getByOrderNo(orderNo);
        if (order == null) return CommonResult.failed("订单不存在");
        return CommonResult.success(autoTransitService.generateRoute(order));
    }

    /**
     * 触发一键全网智能调度 (异步任务)
     */
    @PostMapping("/auto-dispatch")
    public CommonResult<Void> autoDispatch(@RequestBody Map<String, String> payload) {
        String orderNo = payload.get("orderNo");
        if (orderNo == null || orderNo.isEmpty()) {
            return CommonResult.failed("运单号不能为空");
        }
        // 调用异步服务
        autoTransitService.startAutoTransit(orderNo);
        return CommonResult.success(null);
    }

    /**
     * 收件人姓名脱敏：张三 → 张**
     */
    private String maskName(String name) {
        if (name == null || name.length() <= 1) return name;
        StringBuilder sb = new StringBuilder();
        sb.append(name.charAt(0));
        for (int i = 1; i < name.length(); i++) {
            sb.append('*');
        }
        return sb.toString();
    }
}
