package com.logistics.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录成功响应 VO
 */
@Data
@Builder
public class LoginVO {

    /** 用户/从业人员/管理员 数据库主键 */
    private Long id;

    /** 账号 */
    private String username;

    /** 显示名称（昵称/真实姓名/角色名） */
    private String displayName;

    /**
     * 角色类型: 1-消费者 2-快递员 3-管理员
     */
    private Integer roleType;

    /**
     * 登录会话令牌 (Session ID)
     */
    private String token;

    // 快递员所属网点扩展信息
    private Long stationId;
    private String stationName;
    private Double longitude;
    private Double latitude;
}
