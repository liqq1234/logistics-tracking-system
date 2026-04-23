package com.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 运单异常上报及干预 (LogisticsException)
 */
@Data
@TableName("logistics_exception")
public class LogisticsException implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long courierId;
    private String exceptionType;
    private String description;
    private String imageUrl;

    // 处理状态 (0:系统待处理, 1:处理中, 2:已解决)
    private Integer status;
    private Long handlerId;
    private String handleResult;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
