package com.logistics.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.api.CommonResult;
import com.logistics.dto.OrderQueryParam;
import com.logistics.entity.Admin;
import com.logistics.entity.LogisticsException;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.AdminMapper;
import com.logistics.service.LogisticsExceptionService;
import com.logistics.service.LogisticsOrderService;
import lombok.Data;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员：订单中心与异常处理
 */
@RestController
@RequestMapping("/admin")
public class AdminOrderController {

    @Autowired
    private LogisticsOrderService orderService;

    @Autowired
    private LogisticsExceptionService exceptionService;

    @Autowired
    private AdminMapper adminMapper;

    /**
     * 全局订单多条件搜索
     */
    @PostMapping("/orders/search")
    public CommonResult<Page<LogisticsOrder>> searchOrders(
            @RequestBody OrderQueryParam param,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return CommonResult.success(orderService.adminOrderSearch(param, pageNum, pageSize));
    }

    /**
     * 异常列表
     */
    @GetMapping("/exceptions")
    public CommonResult<Page<LogisticsException>> getExceptions(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return CommonResult.success(exceptionService.listAllExceptions(pageNum, pageSize));
    }

    /**
     * 记录异常处理
     */
    @PostMapping("/exceptions/resolve")
    public CommonResult<Void> resolveException(@RequestBody ResolveReq req) {
        Admin admin = getCurrentAdmin();
        if (admin == null) return CommonResult.unauthorized(null);
        
        boolean ok = exceptionService.resolveException(req.getId(), req.getResult(), admin);
        return ok ? CommonResult.success(null) : CommonResult.failed("处理异常失败，请重试");
    }

    private Admin getCurrentAdmin() {
        String principal = (String) SecurityUtils.getSubject().getPrincipal(); // "3:admin"
        if (principal == null || !principal.startsWith("3:")) return null;
        return adminMapper.selectByUsername(principal.split(":")[1]);
    }

    @Data
    public static class ResolveReq {
        private Long id;
        private String result;
    }
}
