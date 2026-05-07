package com.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.entity.ExceptionTicket;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.ExceptionTicketMapper;
import com.logistics.service.ExceptionTicketService;
import com.logistics.service.LogisticsOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ExceptionTicketServiceImpl extends ServiceImpl<ExceptionTicketMapper, ExceptionTicket> implements ExceptionTicketService {

    @Autowired
    private LogisticsOrderService logisticsOrderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reportException(ExceptionTicket ticket) {
        ticket.setStatus(0); // 待审核
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        
        // 1. 保存工单
        boolean saveTicket = this.save(ticket);

        // 2. 将关联订单标记为异常状态
        if (saveTicket && ticket.getOrderNo() != null) {
            logisticsOrderService.updateOrderExceptionStatus(ticket.getOrderNo(), true);
        }
        return saveTicket;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditTicket(Long id, Integer status, String auditRemark) {
        ExceptionTicket ticket = this.getById(id);
        if (ticket == null) {
            return false;
        }
        
        ticket.setStatus(status);
        ticket.setAuditRemark(auditRemark);
        ticket.setUpdateTime(LocalDateTime.now());
        boolean updateTicket = this.updateById(ticket);

        // 如果异常已解决 (状态为2)，则将订单的异常标记解除
        if (updateTicket && status == 2) {
            logisticsOrderService.updateOrderExceptionStatus(ticket.getOrderNo(), false);
        }

        return updateTicket;
    }
}
