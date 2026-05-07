package com.logistics.service;

import com.logistics.vo.StatisticsVO;

/**
 * 后台统计业务接口
 */
public interface StatisticsService {

    /**
     * 获取全站 Dashboard 统计数据
     */
    StatisticsVO getDashboardData();

    /**
     * 获取快递员个人绩效统计数据
     */
    java.util.Map<String, Object> getCourierPerformanceData(Long courierId);

    /**
     * 获取全网网点绩效排名列表
     */
    java.util.List<java.util.Map<String, Object>> getStationPerformanceList();
    /**
     * 获取全网订单地理分布数据（用于热力图）
     */
    java.util.List<java.util.Map<String, Object>> getGeoDistributionData();

    /**
     * 获取网点库存概览统计（今日进港、今日出港）
     */
    java.util.Map<String, Long> getInventorySummary();
}
