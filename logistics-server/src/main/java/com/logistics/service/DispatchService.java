package com.logistics.service;

import com.logistics.entity.LogisticsOrder;

/**
 * 自动分配/调度引擎接口
 */
public interface DispatchService {

    /**
     * 根据订单地址自动寻找并匹配最合适的快递员
     * @param order 订单实体
     * @return 匹配到的快递员ID，若无匹配则返回null
     */
    Long autoAssignCourier(LogisticsOrder order);
}
