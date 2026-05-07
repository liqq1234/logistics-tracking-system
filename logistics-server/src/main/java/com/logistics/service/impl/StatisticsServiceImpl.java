package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.logistics.entity.ExceptionTicket;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.ExceptionTicketMapper;
import com.logistics.mapper.LogisticsOrderMapper;
import com.logistics.mapper.LogisticsTraceMapper;
import com.logistics.service.StatisticsService;
import com.logistics.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计业务实现：使用 MyBatis-Plus 的非 Lambda 方式进行 Group By 简单统计
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private LogisticsOrderMapper orderMapper;

    @Autowired
    private ExceptionTicketMapper exceptionTicketMapper;

    @Autowired
    private LogisticsTraceMapper traceMapper;

    @Override
    public StatisticsVO getDashboardData() {
        StatisticsVO vo = new StatisticsVO();

        // 1. 状态分布统计 (0-4)
        List<Map<String, Object>> statusRaw = orderMapper.selectMaps(
                new QueryWrapper<LogisticsOrder>()
                        .select("status, count(*) as count")
                        .groupBy("status")
        );
        vo.setStatusDistribution(statusRaw.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            Integer s = (Integer) m.get("status");
            map.put("name", resolveStatusName(s));
            map.put("value", m.get("count"));
            return map;
        }).collect(Collectors.toList()));

        // 2. 趋势统计 (近七天)
        // 简单模拟直接查表日期，真实场景可优化 SQL 或补齐空点
        List<Map<String, Object>> trendRaw = orderMapper.selectMaps(
                new QueryWrapper<LogisticsOrder>()
                        .select("DATE(create_time) as date, count(*) as count")
                        .groupBy("DATE(create_time)")
                        .orderByDesc("DATE(create_time)")
                        .last("LIMIT 7")
        );
        // Reverse to ascending for display
        Collections.reverse(trendRaw);
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        trendRaw.forEach(m -> {
            dates.add(String.valueOf(m.get("date")));
            counts.add((Long) m.get("count"));
        });
        vo.setTrend(new StatisticsVO.TrendData(dates, counts));

        // 3. 漏斗图：直接使用状态分布数据，但按照业务流程排序
        List<Map<String, Object>> funnel = new ArrayList<>(vo.getStatusDistribution());
        funnel.sort(Comparator.comparingInt(m -> getStatusOrder((String) m.get("name"))));
        vo.setFunnelData(funnel);

        // 4. 热力图：按收件城市统计订单流向热度
        List<Map<String, Object>> heatmapRaw = orderMapper.selectMaps(
                new QueryWrapper<LogisticsOrder>()
                        .select("receiver_city as name, count(*) as value")
                        .groupBy("receiver_city")
                        .orderByDesc("count(*)")
                        .last("LIMIT 15")
        );
        vo.setHeatmapData(heatmapRaw);
        
        // 5. 省份分布数据 (用于地图)
        vo.setProvinceData(orderMapper.getGeoDistribution());

        return vo;
    }

    @Override
    public Map<String, Object> getCourierPerformanceData(Long courierId) {
        Map<String, Object> stats = new HashMap<>();

        // 1. 今日揽收单量 (状态 >= 1 的订单，且创建时间是今天)
        Long todayPickup = orderMapper.selectCount(
                new QueryWrapper<LogisticsOrder>()
                        .eq("courier_id", courierId)
                        .ge("status", 1)
                        .apply("DATE(create_time) = CURDATE()")
        );
        stats.put("todayPickup", todayPickup);

        // 2. 今日派送单量 (状态为 4 的订单，且更新时间是今天)
        Long todayDelivery = orderMapper.selectCount(
                new QueryWrapper<LogisticsOrder>()
                        .eq("courier_id", courierId)
                        .eq("status", 4)
                        .apply("DATE(update_time) = CURDATE()")
        );
        stats.put("todayDelivery", todayDelivery);

        // 3. 今日预估收入 (揽收5元/件，派送2元/件)
        double income = todayPickup * 5.0 + todayDelivery * 2.0;
        stats.put("todayIncome", income);

        // 4. 综合服务评分 (平均分)
        List<Map<String, Object>> ratingMap = orderMapper.selectMaps(
                new QueryWrapper<LogisticsOrder>()
                        .select("AVG(score_speed) as speed, AVG(score_service) as service")
                        .eq("courier_id", courierId)
                        .isNotNull("score_speed")
        );
        
        double finalRating = 5.0;
        if (ratingMap != null && !ratingMap.isEmpty() && ratingMap.get(0) != null) {
            Map<String, Object> firstRow = ratingMap.get(0);
            if (firstRow.get("speed") != null && firstRow.get("service") != null) {
                double avgSpeed = ((Number) firstRow.get("speed")).doubleValue();
                double avgService = ((Number) firstRow.get("service")).doubleValue();
                finalRating = Math.round((avgSpeed + avgService) / 2.0 * 10) / 10.0;
            }
        }
        stats.put("rating", finalRating);

        // 5. 今日异常报备数
        Long exceptions = exceptionTicketMapper.selectCount(
                new QueryWrapper<ExceptionTicket>()
                        .eq("reporter_id", courierId)
                        .apply("DATE(create_time) = CURDATE()")
        );
        stats.put("totalExceptions", exceptions);

        // 6. 近7日趋势统计 (优化为聚合查询)
        List<Map<String, Object>> pickupTrend = orderMapper.getCourierPickupTrend(courierId);
        List<Map<String, Object>> deliveryTrend = orderMapper.getCourierDeliveryTrend(courierId);

        Map<String, Long> pickupMap = pickupTrend.stream()
                .collect(Collectors.toMap(m -> String.valueOf(m.get("day")), m -> (Long) m.get("count")));
        Map<String, Long> deliveryMap = deliveryTrend.stream()
                .collect(Collectors.toMap(m -> String.valueOf(m.get("day")), m -> (Long) m.get("count")));

        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DATE, -i);
            String fullDateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
            String displayDateStr = new java.text.SimpleDateFormat("MM-dd").format(cal.getTime());

            Map<String, Object> dayTrend = new HashMap<>();
            dayTrend.put("day", displayDateStr);
            dayTrend.put("pickup", pickupMap.getOrDefault(fullDateStr, 0L));
            dayTrend.put("delivery", deliveryMap.getOrDefault(fullDateStr, 0L));
            trend.add(dayTrend);
        }
        stats.put("weeklyTrend", trend);

        return stats;
    }

    @Override
    public List<Map<String, Object>> getStationPerformanceList() {
        return orderMapper.getStationPerformance();
    }

    @Override
    public List<Map<String, Object>> getGeoDistributionData() {
        return orderMapper.getGeoDistribution();
    }

    @Override
    public Map<String, Long> getInventorySummary() {
        Map<String, Long> summary = new HashMap<>();

        // 1. 今日进港 (包含“到达”关键字的轨迹)
        Long todayIn = traceMapper.selectCount(
                new QueryWrapper<com.logistics.entity.LogisticsTrace>()
                        .like("action_type", "到达")
                        .apply("DATE(create_time) = CURDATE()")
        );
        summary.put("todayIn", todayIn);

        // 2. 今日出港 (包含“离开”或“发货”关键字的轨迹)
        Long todayOut = traceMapper.selectCount(
                new QueryWrapper<com.logistics.entity.LogisticsTrace>()
                        .and(w -> w.like("action_type", "离开").or().like("action_type", "发货"))
                        .apply("DATE(create_time) = CURDATE()")
        );
        summary.put("todayOut", todayOut);

        return summary;
    }

    private int getStatusOrder(String name) {
        switch (name) {
            case "待发货": return 0;
            case "已揽收": return 1;
            case "运输中": return 2;
            case "正在派送": return 3;
            case "已签收": return 4;
            default: return 5;
        }
    }

    private String resolveStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待发货";
            case 1: return "已揽收";
            case 2: return "运输中";
            case 3: return "正在派送";
            case 4: return "已签收";
            default: return "其他";
        }
    }
}
