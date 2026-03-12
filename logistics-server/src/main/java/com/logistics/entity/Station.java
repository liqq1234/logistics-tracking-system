package com.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物流网点/站点实体 (Station)
 */
@Data
@TableName("station")
public class Station implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String stationName;
    private String province;
    private String city;
    private String district;
    private String address;

    // 经纬度
    private BigDecimal longitude;
    private BigDecimal latitude;

    private String contactName;
    private String contactPhone;
    private LocalDateTime createTime;
}
