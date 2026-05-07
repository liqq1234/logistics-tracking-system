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
    public Page<LogisticsOrder> listCourierTasks(Long courierId, Long stationId, String type, int pageNum, int pageSize) {
        Page<LogisticsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<LogisticsOrder>();

        if ("pickup".equals(type)) {
            // 待揽收：归属该快递员且尚未揽收
            wrapper.eq(LogisticsOrder::getStatus, 0)
                   .eq(LogisticsOrder::getCourierId, courierId);
        } else if ("transit".equals(type)) {
            // 运输中：已揽收(1) 或 中转途中(2)，由他负责
            wrapper.in(LogisticsOrder::getStatus, Arrays.asList(1, 2))
                   .eq(LogisticsOrder::getCourierId, courierId);
        } else if ("delivery".equals(type)) {
            // 待派送：已到达末端(3)，等待最后一公里配送
            wrapper.eq(LogisticsOrder::getStatus, 3)
                   .eq(LogisticsOrder::getCourierId, courierId);
        } else if ("finished".equals(type)) {
            // 已完成：已签收(4)
            wrapper.eq(LogisticsOrder::getStatus, 4)
                   .eq(LogisticsOrder::getCourierId, courierId);
        }

        return logisticsOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<LogisticsOrder> listGrabPool(Long stationId, int pageNum, int pageSize) {
        Page<LogisticsOrder> page = new Page<>(pageNum, pageSize);
        // 查询未分配快递员的待发货订单
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<LogisticsOrder>()
                .eq(LogisticsOrder::getStatus, 0)
                .isNull(LogisticsOrder::getCourierId)
                .orderByDesc(LogisticsOrder::getCreateTime);
        return logisticsOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean grabOrder(String orderNo, Long courierId) {
        return logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
                        .isNull(LogisticsOrder::getCourierId) // 乐观锁：确保没人抢
                        .set(LogisticsOrder::getCourierId, courierId)
        ) > 0;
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
                        .set(LogisticsOrder::getReviewContent, request.getReviewContent())
        );
        return rows > 0;
    }

    // ----------------------------------------------------------------
    // 创建新订单
    // ----------------------------------------------------------------

    @Autowired
    private com.logistics.service.DispatchService dispatchService;

    @Override
    public boolean createOrder(LogisticsOrder order) {
        // 自动分派逻辑：下单时尝试根据发件地址分配快递员
        Long courierId = dispatchService.autoAssignCourier(order);
        if (courierId != null) {
            order.setCourierId(courierId);
            order.setIsAutoAssign(true);
        }
        
        // 模拟生成工业级三段码 (路由码)
        String rCity = order.getReceiverCity() != null ? order.getReceiverCity() : "XX";
        String rProv = order.getReceiverProvince() != null ? order.getReceiverProvince() : "XX";
        String pCode = String.format("%03d", Math.abs(rProv.hashCode()) % 1000);
        String cCode = String.format("%02d", Math.abs(rCity.hashCode()) % 100);
        String nCode = String.format("%03d", (int)(Math.random() * 1000));
        order.setRoutingCode(pCode + "-" + cCode + "-" + nCode);

        return logisticsOrderMapper.insert(order) > 0;
    }

    // ----------------------------------------------------------------
    // 更新异常状态
    // ----------------------------------------------------------------

    @Override
    public boolean updateOrderExceptionStatus(String orderNo, boolean isException) {
        return logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
                        .set(LogisticsOrder::getIsException, isException)) > 0;
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> listStationInventory(Long stationId) {
        // 由于目前的 Mapper 方法 selectStationInventory 并没有带 stationId 过滤
        // 在真实场景中应该过滤当前网点，这里我们先调用通用的，后续可扩展
        return logisticsOrderMapper.selectStationInventory();
    }

    @Override
    public boolean assignCourier(String orderNo, Long courierId) {
        return logisticsOrderMapper.update(null,
                new LambdaUpdateWrapper<LogisticsOrder>()
                        .eq(LogisticsOrder::getOrderNo, orderNo)
                        .set(LogisticsOrder::getCourierId, courierId)
        ) > 0;
    }

    @Override
    public java.util.List<LogisticsOrder> listStationReviews(String stationName) {
        return logisticsOrderMapper.selectStationReviews(stationName);
    }
}
