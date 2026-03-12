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
}
