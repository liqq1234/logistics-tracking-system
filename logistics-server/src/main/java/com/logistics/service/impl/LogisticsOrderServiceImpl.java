package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.dto.OrderReviewRequest;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.LogisticsOrderMapper;
import com.logistics.service.LogisticsOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 * 物流订单业务实现
 */
@Service
public class LogisticsOrderServiceImpl implements LogisticsOrderService {

    @Autowired
    private LogisticsOrderMapper logisticsOrderMapper;

    // ----------------------------------------------------------------
    // 公共查询
    // ----------------------------------------------------------------

    @Override
    public LogisticsOrder getByOrderNo(String orderNo) {
        return logisticsOrderMapper.selectOne(
                new LambdaQueryWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
        );
    }

    // ----------------------------------------------------------------
    // 消费者端：订单列表
    // ----------------------------------------------------------------

    @Override
    public Page<LogisticsOrder> listUserOrders(Long userId, String statusType, int pageNum, int pageSize) {
        Page<LogisticsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<LogisticsOrder>()
                .eq(LogisticsOrder::getUserId, userId)
                .orderByDesc(LogisticsOrder::getCreateTime);

        // 按状态类型过滤
        switch (statusType == null ? "all" : statusType) {
            case "pending":
                // 待发货
                wrapper.eq(LogisticsOrder::getStatus, 0);
                break;
            case "transporting":
                // 已揽收 + 运输中 + 正在派送
                wrapper.in(LogisticsOrder::getStatus, Arrays.asList(1, 2, 3));
                break;
            case "finished":
                // 已签收
                wrapper.eq(LogisticsOrder::getStatus, 4);
                break;
            default:
                // all: 全部，不附加状态过滤
                break;
        }

        return logisticsOrderMapper.selectPage(page, wrapper);
    }

    // ----------------------------------------------------------------
    // 快递员端：任务列表
    // ----------------------------------------------------------------

    @Override
    public Page<LogisticsOrder> listCourierTasks(Long stationId, String type, int pageNum, int pageSize) {
        Page<LogisticsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<LogisticsOrder>();

        if ("pickup".equals(type)) {
            // 待揽收：主网点匹配且状态为 0
            wrapper.eq(LogisticsOrder::getStatus, 0);
            // 这里假设 stationId 代表该订单当前的归属地（例如发货地所属网点）
            // 简单处理：仅通过状态筛选
        } else if ("delivery".equals(type)) {
            // 待派送：状态为 2 或 3
            wrapper.in(LogisticsOrder::getStatus, Arrays.asList(2, 3));
        }

        return logisticsOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<LogisticsOrder> adminOrderSearch(com.logistics.dto.OrderQueryParam param, int pageNum, int pageSize) {
        Page<LogisticsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<>();

        if (param != null) {
            wrapper.eq(org.springframework.util.StringUtils.hasText(param.getOrderNo()), LogisticsOrder::getOrderNo, param.getOrderNo())
                   .eq(org.springframework.util.StringUtils.hasText(param.getSenderPhone()), LogisticsOrder::getSenderPhone, param.getSenderPhone())
                   .eq(org.springframework.util.StringUtils.hasText(param.getReceiverPhone()), LogisticsOrder::getReceiverPhone, param.getReceiverPhone())
                   .eq(param.getStatus() != null, LogisticsOrder::getStatus, param.getStatus())
                   .eq(param.getIsException() != null, LogisticsOrder::getIsException, param.getIsException())
                   .ge(param.getStartTime() != null, LogisticsOrder::getCreateTime, param.getStartTime())
                   .le(param.getEndTime() != null, LogisticsOrder::getCreateTime, param.getEndTime());
        }
        wrapper.orderByDesc(LogisticsOrder::getCreateTime);

        return logisticsOrderMapper.selectPage(page, wrapper);
    }

    // ----------------------------------------------------------------
    // 消费者端：确认收货（状态 3 → 4）
    // ----------------------------------------------------------------

    @Override
    public boolean confirmReceipt(String orderNo, Long userId) {
        // 先查询订单，验证归属权和当前状态
        LogisticsOrder order = logisticsOrderMapper.selectOne(
                new LambdaQueryWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
                        .eq(LogisticsOrder::getUserId, userId)
        );
        if (order == null) {
            // 订单不存在或不属于该用户
            return false;
        }
        if (order.getStatus() != 3) {
            // 只有"正在派送"状态才能确认收货
            return false;
        }

        // 更新状态为已签收
        int rows = logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
                        .eq(LogisticsOrder::getUserId, userId)
                        .set(LogisticsOrder::getStatus, 4)
        );
        return rows > 0;
    }

    // ----------------------------------------------------------------
    // 消费者端：提交评价
    // ----------------------------------------------------------------

    @Override
    public boolean submitReview(OrderReviewRequest request, Long userId) {
        // 验证归属权 + 状态必须为已签收
        LogisticsOrder order = logisticsOrderMapper.selectOne(
                new LambdaQueryWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, request.getOrderNo())
                        .eq(LogisticsOrder::getUserId, userId)
                        .eq(LogisticsOrder::getStatus, 4)
        );
        if (order == null) {
            return false;
        }
        // 防止重复评价
        if (order.getScoreSpeed() != null && order.getScoreSpeed() > 0) {
            return false;
        }

        int rows = logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, request.getOrderNo())
                        .eq(LogisticsOrder::getUserId, userId)
                        .set(LogisticsOrder::getScoreSpeed, request.getSpeedScore())
                        .set(LogisticsOrder::getScoreService, request.getServiceScore())
        );
        return rows > 0;
    }
}
