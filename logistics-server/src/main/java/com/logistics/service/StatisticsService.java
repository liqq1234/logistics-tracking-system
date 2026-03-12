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
}
