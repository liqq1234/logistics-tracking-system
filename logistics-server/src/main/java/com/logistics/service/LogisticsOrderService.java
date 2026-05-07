package com.logistics.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.dto.OrderReviewRequest;
import com.logistics.entity.LogisticsOrder;

/**
 * 物流订单业务接口
 */
public interface LogisticsOrderService {

    /**
     * 根据运单号查询订单
     *
     * @param orderNo 运单号
     * @return 订单实体，不存在则返回 null
     */
    LogisticsOrder getByOrderNo(String orderNo);

    /**
     * 查询消费者名下的订单列表
     *
     * @param userId     消费者 ID
     * @param statusType 筛选类型: all / pending / transporting / finished
     * @param pageNum    页码（从 1 开始）
     * @param pageSize   每页数量
     * @return 分页订单结果
     */
    Page<LogisticsOrder> listUserOrders(Long userId, String statusType, int pageNum, int pageSize);

    /**
     * 消费者确认收货（状态 3→4）
     *
     * @param orderNo 运单号
     * @param userId  当前登录消费者 ID（防越权）
     * @return 成功返回 true，否则 false
     */
    boolean confirmReceipt(String orderNo, Long userId);

    /**
     * 快递员查询任务（待揽收/派件/我抢到的）
     */
    Page<LogisticsOrder> listCourierTasks(Long courierId, Long stationId, String type, int pageNum, int pageSize);

    /**
     * 获取待抢单池（同一网点且未分配快递员的待揽收订单）
     */
    Page<LogisticsOrder> listGrabPool(Long stationId, int pageNum, int pageSize);

    /**
     * 快递员抢单
     */
    boolean grabOrder(String orderNo, Long courierId);

    /**
     * 管理员全局搜索订单
     */
    Page<LogisticsOrder> adminOrderSearch(com.logistics.dto.OrderQueryParam param, int pageNum, int pageSize);

    /**
     * 提交物流服务评价
     */
    boolean submitReview(OrderReviewRequest request, Long userId);

    /**
     * 创建新订单
     */
    boolean createOrder(LogisticsOrder order);

    /**
     * 更新订单的异常状态
     */
    boolean updateOrderExceptionStatus(String orderNo, boolean isException);
    /**
     * 获取指定网点的库存预警列表
     */
    java.util.List<java.util.Map<String, Object>> listStationInventory(Long stationId);

    /**
     * 管理员指派快递员
     */
    boolean assignCourier(String orderNo, Long courierId);

    /**
     * 获取指定网点的评价列表
     */
    java.util.List<LogisticsOrder> listStationReviews(String stationName);
}
