package com.logistics.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.logistics.entity.ExceptionTicket;

public interface ExceptionTicketService extends IService<ExceptionTicket> {
    
    /**
     * 快递员上报异常工单
     */
    boolean reportException(ExceptionTicket ticket);

    /**
     * 管理员审核/处理异常工单
     */
    boolean auditTicket(Long id, Integer status, String auditRemark);
}
