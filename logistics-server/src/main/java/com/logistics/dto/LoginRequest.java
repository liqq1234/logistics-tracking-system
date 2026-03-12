package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 登录请求 DTO
 */
@Data
public class LoginRequest {

    @NotBlank(message = "账号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 角色类型: 1-消费者 2-快递员/从业人员 3-管理员
     */
    @NotNull(message = "角色类型不能为空")
    private Integer roleType;
}
