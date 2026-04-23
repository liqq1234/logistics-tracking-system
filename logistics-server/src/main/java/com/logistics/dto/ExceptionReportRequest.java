package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 异常上报请求
 */
@Data
public class ExceptionReportRequest {

    @NotBlank(message = "运单号不能为空")
    private String orderNo;

    /**
     * 异常类型：破损 / 丢件 / 延误 / 其他
     */
    @NotBlank(message = "异常类型不能为空")
    private String type;

    /**
     * 详细内容
     */
    @NotBlank(message = "异常内容不能为空")
    private String content;

    private String imageUrl;
}
