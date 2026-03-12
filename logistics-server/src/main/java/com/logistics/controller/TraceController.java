package com.logistics.controller;

import com.logistics.common.api.CommonResult;
import com.logistics.entity.LogisticsOrder;
import com.logistics.entity.LogisticsTrace;
import com.logistics.service.LogisticsOrderService;
import com.logistics.service.LogisticsTraceService;
import com.logistics.vo.OrderDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 物流轨迹控制器（核心查询接口，公开访问，无需登录）
 */
@RestController
@RequestMapping("/trace")
public class TraceController {

    @Autowired
    private LogisticsOrderService logisticsOrderService;

    @Autowired
    private LogisticsTraceService logisticsTraceService;

    /**
     * 根据运单号查询完整物流时间轴（含地图坐标）
     * GET /api/trace/query/{orderNo}
     *
     * @param orderNo 运单号（全局唯一）
     * @return 订单基本信息 + 物流轨迹列表（按时间倒序）+ 地图坐标数组（按时间正序）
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
                .map(t -> new OrderDetailVO.MapPoint(t.getCurrentLng(), t.getCurrentLat()))
                .collect(Collectors.toList());

        // 4. 组装响应 VO
        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setGoodsName(order.getGoodsName());
        vo.setWeight(order.getWeight());
        vo.setSenderName(order.getSenderName());
        vo.setReceiverName(maskName(order.getReceiverName()));
        vo.setReceiverCity(order.getReceiverCity());
        vo.setReceiverProvince(order.getReceiverProvince());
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
