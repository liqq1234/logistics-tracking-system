package com.logistics.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.api.CommonResult;
import com.logistics.entity.ExceptionTicket;
import com.logistics.service.ExceptionTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 异常工单控制器
 */
@RestController
@RequestMapping("/exception")
public class ExceptionTicketController {

    @Autowired
    private ExceptionTicketService exceptionTicketService;

    /**
     * [快递员端] 提交异常工单
     */
    @PostMapping("/report")
    public CommonResult<Boolean> report(@RequestBody ExceptionTicket ticket) {
        return CommonResult.success(exceptionTicketService.reportException(ticket));
    }

    /**
     * [管理员端] 分页查询异常工单
     */
    @GetMapping("/page")
    public CommonResult<Page<ExceptionTicket>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {
        
        LambdaQueryWrapper<ExceptionTicket> queryWrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            queryWrapper.eq(ExceptionTicket::getStatus, status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.eq(ExceptionTicket::getOrderNo, orderNo);
        }
        queryWrapper.orderByDesc(ExceptionTicket::getCreateTime);

        Page<ExceptionTicket> page = new Page<>(current, size);
        return CommonResult.success(exceptionTicketService.page(page, queryWrapper));
    }

    /**
     * [管理员端] 审核处理工单
     */
    @PostMapping("/audit")
    public CommonResult<Boolean> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = (Integer) params.get("status");
        String auditRemark = (String) params.get("auditRemark");
        
        return CommonResult.success(exceptionTicketService.auditTicket(id, status, auditRemark));
    }

    /**
     * [快递员端] 获取自己上报的异常工单
     */
    @GetMapping("/myPage")
    public CommonResult<Page<ExceptionTicket>> myPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long reporterId) {
        
        LambdaQueryWrapper<ExceptionTicket> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ExceptionTicket::getReporterId, reporterId);
        queryWrapper.orderByDesc(ExceptionTicket::getCreateTime);

        Page<ExceptionTicket> page = new Page<>(current, size);
        return CommonResult.success(exceptionTicketService.page(page, queryWrapper));
    }
}
