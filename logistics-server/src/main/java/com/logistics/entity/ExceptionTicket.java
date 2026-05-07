package com.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常工单表
 */
@Data
@TableName("logistics_exception_ticket")
public class ExceptionTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long reporterId;
    private String reporterName;
    private String exceptionType;
    private String description;
    private String photoUrl;
    
    // 状态: 0-待审核, 1-处理中, 2-已解决, 3-已驳回
    private Integer status;
    private String auditRemark;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
