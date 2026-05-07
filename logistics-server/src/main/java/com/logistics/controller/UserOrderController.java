package com.logistics.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.api.CommonResult;
import com.logistics.dto.OrderReviewRequest;
import com.logistics.entity.LogisticsOrder;
import com.logistics.entity.User;
import com.logistics.mapper.UserMapper;
import com.logistics.service.LogisticsOrderService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 消费者订单控制器（需登录，roleType=1）
 */
@RestController
@RequestMapping("/user")
public class UserOrderController {

    @Autowired
    private LogisticsOrderService logisticsOrderService;

    @Autowired
    private UserMapper userMapper;

    // ----------------------------------------------------------------
    // 我的订单列表
    // ----------------------------------------------------------------

    /**
     * 获取当前消费者的订单列表（支持状态筛选 + 分页）
     * GET /api/user/orders?type=all&page=1&size=10
     *
     * @param type     状态类型: all / pending / transporting / finished
     * @param pageNum  页码（默认 1）
     * @param pageSize 每页数量（默认 10）
     */
    @GetMapping("/orders")
    public CommonResult<Page<LogisticsOrder>> getOrders(
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        Long userId = getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized(null);
        }

        Page<LogisticsOrder> result = logisticsOrderService.listUserOrders(userId, type, pageNum, pageSize);
        return CommonResult.success(result);
    }

    // ----------------------------------------------------------------
    // 确认收货
    // ----------------------------------------------------------------

    /**
     * 确认收货（仅当前用户 + 状态为"正在派送"时有效）
     * POST /api/user/orders/confirm
     * Body: { "orderNo": "LS2024030100001" }
     */
    @PostMapping("/orders/confirm")
    public CommonResult<Void> confirmReceipt(@RequestBody @Validated ConfirmRequest req) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized(null);
        }

        boolean ok = logisticsOrderService.confirmReceipt(req.getOrderNo(), userId);
        if (!ok) {
            return CommonResult.failed("确认签收失败：运单不存在、不属于您，或当前状态不符合要求");
        }
        return CommonResult.success(null, "签收成功，感谢选用我们的服务！");
    }

    // ----------------------------------------------------------------
    // 物流评价
    // ----------------------------------------------------------------

    /**
     * 提交物流服务评价（已签收后方可评价，且只能评价一次）
     * POST /api/user/orders/review
     * Body: { "orderNo": "...", "speedScore": 5, "serviceScore": 4 }
     */
    @PostMapping("/orders/review")
    public CommonResult<Void> submitReview(@RequestBody @Validated OrderReviewRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized(null);
        }

        boolean ok = logisticsOrderService.submitReview(request, userId);
        if (!ok) {
            return CommonResult.failed("评价失败：运单不存在、未签收、不属于您，或已评价过");
        }
        return CommonResult.success(null, "评价提交成功，感谢您的反馈！");
    }

    // ----------------------------------------------------------------
    // 智能下单
    // ----------------------------------------------------------------
    
    /**
     * 提交新运单 (智能下单与运费测算)
     */
    @PostMapping("/orders/create")
    public CommonResult<String> createOrder(@RequestBody LogisticsOrder order) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized(null);
        }
        order.setUserId(userId);
        order.setOrderNo("LS" + System.currentTimeMillis()); // 简单生成规则
        order.setStatus(0); // 0: 待发货/待揽收
        order.setIsException(false);
        order.setScoreSpeed(0);
        order.setScoreService(0);
        
        // 工业级字段赋默认值（防止前端未传）
        if (order.getDeliveryType() == null) order.setDeliveryType("经济件");
        if (order.getVolume() == null) order.setVolume(java.math.BigDecimal.ZERO);
        if (order.getFreightFee() == null) order.setFreightFee(java.math.BigDecimal.valueOf(12.0));
        if (order.getPaymentMethod() == null) order.setPaymentMethod("现付");
        if (order.getPaymentStatus() == null) order.setPaymentStatus(0);

        order.setCreateTime(java.time.LocalDateTime.now());
        order.setUpdateTime(java.time.LocalDateTime.now());
        
        boolean saved = logisticsOrderService.createOrder(order);
        if (saved) {
            return CommonResult.success(order.getOrderNo(), "智能下单成功，已为您分配最近的揽收专员！");
        }
        return CommonResult.failed("下单失败");
    }

    // ----------------------------------------------------------------
    // 工具方法：获取当前登录消费者 ID
    // ----------------------------------------------------------------

    /**
     * 从 Shiro Session 中读取当前登录用户信息，并解析 userId
     * Principal 格式: "1:username"（1 代表消费者角色）
     */
    private Long getCurrentUserId() {
        try {
            Subject subject = SecurityUtils.getSubject();
            if (!subject.isAuthenticated()) return null;
            String principal = (String) subject.getPrincipal(); // 格式: roleType:username
            if (principal == null || !principal.startsWith("1:")) return null;
            String username = principal.split(":", 2)[1];
            User user = userMapper.selectByUsername(username);
            return user != null ? user.getId() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 确认收货请求（内部类）
     */
    @lombok.Data
    public static class ConfirmRequest {
        @javax.validation.constraints.NotBlank(message = "运单号不能为空")
        private String orderNo;
    }
}
