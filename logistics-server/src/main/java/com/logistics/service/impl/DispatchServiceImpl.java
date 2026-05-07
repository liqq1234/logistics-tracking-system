package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.CourierMapper;
import com.logistics.service.DispatchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DispatchServiceImpl implements DispatchService {

    @Autowired
    private CourierMapper courierMapper;

    @Override
    public Long autoAssignCourier(LogisticsOrder order) {
        // 1. 获取下单地址（揽收阶段匹配发件人地址，如果是派送阶段逻辑可类似，这里以初始揽收指派为例）
        String address = order.getSenderAddress();
        if (address == null || address.isEmpty()) {
            return null;
        }

        // 2. 查询所有在岗快递员
        List<Courier> couriers = courierMapper.selectList(
                new LambdaQueryWrapper<Courier>()
                        .eq(Courier::getStatus, true)
                        .isNotNull(Courier::getServiceRegion)
        );

        // 3. 关键词匹配逻辑：地址包含快递员片区
        for (Courier courier : couriers) {
            String region = courier.getServiceRegion();
            if (address.contains(region)) {
                log.info("自动派单：订单 {} 匹配到快递员 {} (片区: {})", 
                        order.getOrderNo(), courier.getRealName(), region);
                return courier.getId();
            }
        }

        // 4. 兜底：如果没匹配到具体片区，则匹配该网点下第一个空闲快递员（如果有 stationId 约束）
        // 也可以留空进入抢单大厅
        return null;
    }
}
