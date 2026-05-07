package com.logistics.controller;

import com.logistics.common.api.CommonResult;
import com.logistics.dto.LoginRequest;
import com.logistics.service.AuthService;
import com.logistics.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 身份认证控制器
 * 提供登录、登出接口，供三种角色统一调用
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 统一登录接口
     * POST /api/auth/login
     * Body: { "username": "admin", "password": "123456", "roleType": 3 }
     */
    @PostMapping("/login")
    public CommonResult<LoginVO> login(@RequestBody @Validated LoginRequest request) {
        LoginVO loginVO = authService.login(request);
        if (loginVO == null) {
            return CommonResult.failed("账号或密码不正确，请检查后重试");
        }
        return CommonResult.success(loginVO, "登录成功");
    }

    /**
     * 登出接口
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public CommonResult<Void> logout() {
        authService.logout();
        return CommonResult.success(null, "已安全退出");
    }

    /**
     * 消费者注册接口
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public CommonResult<Void> register(@RequestBody @Validated com.logistics.dto.RegisterRequest request) {
        boolean ok = authService.register(request);
        if (!ok) {
            return CommonResult.failed("注册失败，用户名已存在");
        }
        return CommonResult.success(null, "注册成功，请登录");
    }

    /**
     * 未授权时的跳转接口（Shiro 重定向至此）
     * GET /api/auth/unauthorized
     */
    @GetMapping("/unauthorized")
    public CommonResult<Void> unauthorized() {
        return CommonResult.unauthorized(null);
    }
}
