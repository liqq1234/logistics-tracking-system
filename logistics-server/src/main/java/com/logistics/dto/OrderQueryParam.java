package com.logistics.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 管理员订单查询参数
 */
@Data
public class OrderQueryParam {
    private String orderNo;
    private String senderPhone;
    private String receiverPhone;
    private Integer status;
    private Boolean isException;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
