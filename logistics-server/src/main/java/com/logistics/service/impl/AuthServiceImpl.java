package com.logistics.service.impl;

import com.logistics.dto.LoginRequest;
import com.logistics.entity.Admin;
import com.logistics.entity.Courier;
import com.logistics.entity.User;
import com.logistics.mapper.AdminMapper;
import com.logistics.mapper.CourierMapper;
import com.logistics.mapper.UserMapper;
import com.logistics.service.AuthService;
import com.logistics.vo.LoginVO;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 身份认证服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private CourierMapper courierMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public LoginVO login(LoginRequest request) {
        // 1. 根据 roleType 查询对应表，确认账号和密码是否匹配
        LoginVO vo = verifyCredentials(request);
        if (vo == null) {
            return null;
        }

        // 2. 使用 Shiro 完成 Session 绑定，后续接口可通过 SecurityUtils.getSubject() 判断是否登录
        try {
            Subject subject = SecurityUtils.getSubject();
            // 将 username 前缀加上 roleType 以区分多角色（Realm 里也需要同步处理）
            String loginToken = buildLoginToken(request.getUsername(), request.getRoleType());
            UsernamePasswordToken token = new UsernamePasswordToken(loginToken, request.getPassword());
            token.setRememberMe(false);
            subject.login(token);
        } catch (Exception e) {
            // Shiro 认证不通过（不应走到这里，因为上面已经验证过，但保险起见）
            return null;
        }
        return vo;
    }

    @Override
    public void logout() {
        Subject subject = SecurityUtils.getSubject();
        if (subject.isAuthenticated()) {
            subject.logout();
        }
    }

    /**
     * 根据 roleType 查询对应表，校验账号密码
     */
    private LoginVO verifyCredentials(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        int roleType = request.getRoleType();

        switch (roleType) {
            case 3: { // 管理员
                Admin admin = adminMapper.selectByUsername(username);
                if (admin != null && password.equals(admin.getPassword())) {
                    return LoginVO.builder()
                            .id(admin.getId())
                            .username(admin.getUsername())
                            .displayName(admin.getRoleName())
                            .roleType(3)
                            .build();
                }
                break;
            }
            case 2: { // 快递员
                Courier courier = courierMapper.selectByUsername(username);
                if (courier != null && password.equals(courier.getPassword())) {
                    return LoginVO.builder()
                            .id(courier.getId())
                            .username(courier.getUsername())
                            .displayName(courier.getRealName())
                            .roleType(2)
                            .build();
                }
                break;
            }
            case 1: { // 消费者
                User user = userMapper.selectByUsername(username);
                if (user != null && password.equals(user.getPassword())) {
                    return LoginVO.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .displayName(user.getNickname() != null ? user.getNickname() : user.getUsername())
                            .roleType(1)
                            .build();
                }
                break;
            }
            default:
                break;
        }
        return null;
    }

    /**
     * 构造 Shiro Token 中的 principal 字符串，格式：roleType:username
     * 例如：3:admin  2:kdy001  1:user1
     */
    public static String buildLoginToken(String username, int roleType) {
        return roleType + ":" + username;
    }
}
