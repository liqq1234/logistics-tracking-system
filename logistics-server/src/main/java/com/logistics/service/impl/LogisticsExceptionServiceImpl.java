package com.logistics.service.impl;

import com.logistics.dto.ExceptionReportRequest;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsException;
import com.logistics.entity.LogisticsOrder;
import com.logistics.entity.LogisticsTrace;
import com.logistics.mapper.LogisticsExceptionMapper;
import com.logistics.mapper.LogisticsOrderMapper;
import com.logistics.mapper.LogisticsTraceMapper;
import com.logistics.service.LogisticsExceptionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 异常记录业务实现
 */
@Service
public class LogisticsExceptionServiceImpl implements LogisticsExceptionService {

    @Autowired
    private LogisticsExceptionMapper exceptionMapper;

    @Autowired
    private LogisticsOrderMapper orderMapper;

    @Autowired
    private LogisticsTraceMapper traceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reportException(ExceptionReportRequest request, Courier courier) {
        // 1. 查找订单
        LogisticsOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<LogisticsOrder>().eq(LogisticsOrder::getOrderNo, request.getOrderNo())
        );
        if (order == null) return false;

        // 2. 写入异常表
        LogisticsException exception = new LogisticsException();
        exception.setOrderNo(request.getOrderNo());
        exception.setExceptionType(request.getType());
        exception.setDescription(request.getContent());
        exception.setImageUrl(request.getImageUrl());
        exception.setCourierId(courier.getId());
        exception.setStatus(0); // 待处理
        exception.setCreateTime(LocalDateTime.now());
        exceptionMapper.insert(exception);

        // 3. 将订单标记为异常状态
        order.setIsException(true);
        orderMapper.updateById(order);

        // 4. 同时在轨迹表中增加一条异常记录
        LogisticsTrace trace = new LogisticsTrace();
        trace.setOrderNo(request.getOrderNo());
        trace.setActionType("⚠ 异常上报");
        trace.setNodeDesc("【异常】" + request.getType() + "：" + request.getContent());
        trace.setOperatorId(courier.getId());
        trace.setOperatorName(courier.getRealName());
        trace.setOperatorPhone(courier.getPhone());
        trace.setStationId(courier.getStationId());
        trace.setHappenTime(LocalDateTime.now());
        traceMapper.insert(trace);

        return true;
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<LogisticsException> listAllExceptions(int pageNum, int pageSize) {
        return exceptionMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<LogisticsException>().orderByDesc(LogisticsException::getCreateTime));
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<LogisticsException> listCourierExceptions(Long courierId, int pageNum, int pageSize) {
        return exceptionMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<LogisticsException>()
                        .eq(LogisticsException::getCourierId, courierId)
                        .orderByDesc(LogisticsException::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resolveException(Long id, String result, com.logistics.entity.Admin admin) {
        LogisticsException exception = exceptionMapper.selectById(id);
        if (exception == null) return false;

        // 1. 更新异常表
        exception.setStatus(2); // 已解决
        exception.setHandleResult(result);
        exception.setHandlerId(admin.getId());
        exception.setUpdateTime(LocalDateTime.now());
        exceptionMapper.updateById(exception);

        // 2. 刷新订单状态
        LogisticsOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<LogisticsOrder>().eq(LogisticsOrder::getOrderNo, exception.getOrderNo())
        );
        if (order != null) {
            order.setIsException(false);
            orderMapper.updateById(order);

            // 3. 记录轨迹
            LogisticsTrace trace = new LogisticsTrace();
            trace.setOrderNo(order.getOrderNo());
            trace.setActionType("✓ 异常处理完成");
            trace.setNodeDesc("【管理员处理】" + result);
            trace.setOperatorId(admin.getId());
            trace.setOperatorName("管理员:" + admin.getUsername());
            trace.setHappenTime(LocalDateTime.now());
            traceMapper.insert(trace);
        }

        return true;
    }
}
