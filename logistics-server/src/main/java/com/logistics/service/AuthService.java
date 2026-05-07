package com.logistics.service;

import com.logistics.dto.LoginRequest;
import com.logistics.vo.LoginVO;

/**
 * 身份认证服务接口
 */
public interface AuthService {

    /**
     * 多角色统一登录：根据 roleType 分发到对应表进行验证
     *
     * @param request 登录请求 (username, password, roleType)
     * @return 登录成功视图对象，验证失败则返回 null
     */
    LoginVO login(LoginRequest request);

    /**
     * 注销登录（清除 Shiro Session）
     */
    void logout();

    /**
     * 消费者注册
     * @param request 注册信息
     * @return 成功返回 true，用户名冲突等原因失败返回 false
     */
    boolean register(com.logistics.dto.RegisterRequest request);
}
