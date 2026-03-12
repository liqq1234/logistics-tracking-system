package com.logistics.service;

import com.logistics.dto.TraceLogRequest;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsTrace;
import java.util.List;

/**
 * 物流轨迹业务接口
 */
public interface LogisticsTraceService {

    /**
     * 根据运单号查询所有轨迹节点，按发生时间倒序排列
     *
     * @param orderNo 运单号
     * @return 轨迹列表（最新节点在前）
     */
    List<LogisticsTrace> listByOrderNo(String orderNo);

    /**
     * 快递员录入新的物流节点 (核心业务)
     * 同时触发订单主表状态自动变更
     *
     * @param request 轨迹录入请求
     * @param courier 当前操作快递员
     * @return 是否保存成功
     */
    boolean addTraceAndNavigate(TraceLogRequest request, Courier courier);

    /**
     * 基本录入方法 (仅保存记录)
     */
    boolean addTrace(LogisticsTrace trace);
}
