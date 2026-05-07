package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.logistics.dto.TraceLogRequest;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsOrder;
import com.logistics.entity.LogisticsTrace;
import com.logistics.mapper.LogisticsOrderMapper;
import com.logistics.mapper.LogisticsTraceMapper;
import com.logistics.service.LogisticsTraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流轨迹业务实现
 */
@Service
public class LogisticsTraceServiceImpl implements LogisticsTraceService {

    @Autowired
    private LogisticsTraceMapper logisticsTraceMapper;

    @Autowired
    private LogisticsOrderMapper logisticsOrderMapper;

    @Override
    public List<LogisticsTrace> listByOrderNo(String orderNo) {
        return logisticsTraceMapper.selectList(
                new LambdaQueryWrapper<LogisticsTrace>()
                        .eq(LogisticsTrace::getOrderNo, orderNo)
                        .orderByDesc(LogisticsTrace::getHappenTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addTraceAndNavigate(TraceLogRequest request, Courier courier) {
        // 1. 保存轨迹记录
        LogisticsTrace trace = new LogisticsTrace();
        trace.setOrderNo(request.getOrderNo());
        trace.setActionType(request.getActionType());
        trace.setNodeDesc(request.getNodeDesc());
        trace.setCurrentLng(request.getLng());
        trace.setCurrentLat(request.getLat());
        trace.setCarrierVehicle(request.getCarrierVehicle());
        trace.setOperatorId(courier.getId());
        trace.setOperatorName(courier.getRealName());
        trace.setOperatorPhone(courier.getPhone());
        trace.setStationId(courier.getStationId());
        trace.setHappenTime(LocalDateTime.now());
        trace.setCreateTime(LocalDateTime.now());
        int rows = logisticsTraceMapper.insert(trace);

        if (rows > 0) {
            // 2. 根据 actionType 同步更新订单状态
            Integer targetStatus = mapActionToStatus(request.getActionType());
            if (targetStatus != null) {
                logisticsOrderMapper.update(null,
                        new LambdaUpdateWrapper<LogisticsOrder>()
                                .eq(LogisticsOrder::getOrderNo, request.getOrderNo())
                                .set(LogisticsOrder::getStatus, targetStatus)
                );
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean addTrace(LogisticsTrace trace) {
        if (trace.getHappenTime() == null) {
            trace.setHappenTime(LocalDateTime.now());
        }
        return logisticsTraceMapper.insert(trace) > 0;
    }

    /**
     * 将动作类型转换为订单状态码
     */
    private Integer mapActionToStatus(String actionType) {
        if (actionType == null) return null;
        if (actionType.contains("揽收") || actionType.contains("入库")) return 1;
        if (actionType.contains("运输") || actionType.contains("发往") || actionType.contains("分拨") || actionType.contains("离开")) return 2;
        if (actionType.contains("派送")) return 3;
        if (actionType.contains("签收")) return 4;
        return null;
    }
}
