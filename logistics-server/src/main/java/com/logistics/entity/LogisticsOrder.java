package com.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄件订单主体类 (LogisticsOrder)
 */
@Data
@TableName("logistics_order")
public class LogisticsOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private String routingCode;
    private Long userId;
    private Long courierId;

    // 发件人信息
    private String senderName;
    private String senderPhone;
    private String senderAddress;

    // 收件人信息
    private String receiverName;
    private String receiverPhone;
    private String receiverProvince;
    private String receiverCity;
    private String receiverAddress;

    // 物品信息
    private String goodsName;
    private BigDecimal weight;
    private String remark;

    // 状态 (0:待发货, 1:已揽收, 2:运输中, 3:正在派送, 4:已签收)
    private Integer status;
    private Boolean isException;
    private Boolean isAutoAssign;

    // 工业级新增核心字段 (时效、计费、签收凭证)
    private String deliveryType;
    private BigDecimal volume;
    private BigDecimal freightFee;
    private String paymentMethod;
    private Integer paymentStatus;
    private String signType;
    private String signImageUrl;

    // 评分
    private Integer scoreSpeed;
    private Integer scoreService;
    private String reviewContent;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
