package com.logistics.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 后台统计数据 VO
 */
@Data
public class StatisticsVO {

    /**
     * 状态统计：[{name: '已签收', value: 10}, ...]
     */
    private List<Map<String, Object>> statusDistribution;

    /**
     * 近 7 天趋势统计：{ dates: ['03-01', ...], counts: [10, 20, ...] }
     */
    private TrendData trend;

    @Data
    @AllArgsConstructor
    public static class TrendData {
        private List<String> dates;
        private List<Long> counts;
    }
}
