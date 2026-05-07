package com.logistics.controller;

import com.logistics.common.api.CommonResult;
import com.logistics.service.StatisticsService;
import com.logistics.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员：数据看板
 */
@RestController
@RequestMapping("/admin")
public class AdminStatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public CommonResult<StatisticsVO> dashboard() {
        return CommonResult.success(statisticsService.getDashboardData());
    }

    @GetMapping("/performance")
    public CommonResult<java.util.List<java.util.Map<String, Object>>> performance() {
        return CommonResult.success(statisticsService.getStationPerformanceList());
    }

    @GetMapping("/stats/geo-distribution")
    public CommonResult<java.util.List<java.util.Map<String, Object>>> geoDistribution() {
        return CommonResult.success(statisticsService.getGeoDistributionData());
    }

    @GetMapping("/stats/inventory-summary")
    public CommonResult<java.util.Map<String, Long>> inventorySummary() {
        return CommonResult.success(statisticsService.getInventorySummary());
    }
}
