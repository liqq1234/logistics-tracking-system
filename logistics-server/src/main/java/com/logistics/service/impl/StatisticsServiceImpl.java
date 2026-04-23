package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.LogisticsOrderMapper;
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
                        .orderByAsc("DATE(create_time)")
                        .last("LIMIT 7")
        );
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

        return vo;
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
