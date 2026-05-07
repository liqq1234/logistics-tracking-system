package com.logistics.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.dto.ExceptionReportRequest;
import com.logistics.entity.Admin;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsException;

/**
 * 异常记录业务接口
 */
public interface LogisticsExceptionService {

    /**
     * 上报异常
     * @param request 异常请求
     * @param courier 快递员信息
     * @return 成功与否
     */
    boolean reportException(ExceptionReportRequest request, Courier courier);

    /**
     * 获取所有异常列表（分页）
     */
    Page<LogisticsException> listAllExceptions(int pageNum, int pageSize);

    /**
     * 获取当前快递员上报的异常列表
     */
    Page<LogisticsException> listCourierExceptions(Long courierId, int pageNum, int pageSize);

    /**
     * 处理/解决异常
     */
    boolean resolveException(Long id, String result, Admin admin);
}
