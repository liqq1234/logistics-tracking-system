package com.logistics.config;

import com.logistics.entity.Admin;
import com.logistics.entity.Courier;
import com.logistics.entity.User;
import com.logistics.mapper.AdminMapper;
import com.logistics.mapper.CourierMapper;
import com.logistics.mapper.UserMapper;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.spring.web.config.DefaultShiroFilterChainDefinition;
import org.apache.shiro.spring.web.config.ShiroFilterChainDefinition;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Shiro 安全框架配置类（接入数据库真实鉴权）
 */
@Configuration
public class ShiroConfig {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private CourierMapper courierMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 自定义 Realm：接入 User/Courier/Admin 三张表进行真实认证
     * Principal 格式：roleType:username（例如 3:admin, 2:kdy001, 1:user1）
     */
    @Bean
    public AuthorizingRealm logisticsRealm() {
        return new AuthorizingRealm() {

            @Override
            protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
                // 当前阶段按角色类型赋予基础权限，后续可扩展
                String principal = (String) principals.getPrimaryPrincipal();
                SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
                if (principal != null && principal.startsWith("3:")) {
                    info.addRole("admin");
                } else if (principal != null && principal.startsWith("2:")) {
                    info.addRole("courier");
                } else {
                    info.addRole("user");
                }
                return info;
            }

            @Override
            protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
                    throws AuthenticationException {
                UsernamePasswordToken upToken = (UsernamePasswordToken) token;
                // principal 格式：roleType:username
                String principal = upToken.getUsername();
                String password = new String(upToken.getPassword());

                if (principal == null || !principal.contains(":")) {
                    throw new UnknownAccountException("无效的登录凭证格式");
                }

                String[] parts = principal.split(":", 2);
                int roleType;
                try {
                    roleType = Integer.parseInt(parts[0]);
                } catch (NumberFormatException e) {
                    throw new UnknownAccountException("无效的角色类型");
                }
                String username = parts[1];

                String dbPassword = null;
                switch (roleType) {
                    case 3: {
                        Admin admin = adminMapper.selectByUsername(username);
                        if (admin != null) dbPassword = admin.getPassword();
                        break;
                    }
                    case 2: {
                        Courier courier = courierMapper.selectByUsername(username);
                        if (courier != null) dbPassword = courier.getPassword();
                        break;
                    }
                    case 1: {
                        User user = userMapper.selectByUsername(username);
                        if (user != null) dbPassword = user.getPassword();
                        break;
                    }
                    default:
                        throw new UnknownAccountException("未知的角色类型");
                }

                if (dbPassword == null) {
                    throw new UnknownAccountException("账号不存在");
                }
                if (!password.equals(dbPassword)) {
                    throw new IncorrectCredentialsException("密码错误");
                }

                // 认证通过，返回 SimpleAuthenticationInfo
                return new SimpleAuthenticationInfo(principal, password, getName());
            }
        };
    }

    /**
     * 安全管理器：将 Realm 注入，提供 authorizer bean
     */
    @Bean
    public DefaultWebSecurityManager defaultWebSecurityManager(AuthorizingRealm logisticsRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(logisticsRealm);
        return securityManager;
    }

    /**
     * Shiro 过滤链配置：控制路由访问权限
     */
    @Bean
    public ShiroFilterChainDefinition shiroFilterChainDefinition() {
        DefaultShiroFilterChainDefinition chainDefinition = new DefaultShiroFilterChainDefinition();
        // 登录、登出、未授权回调接口：任何人可访问
        chainDefinition.addPathDefinition("/auth/**", "anon");
        // 物流轨迹公开查询：任何人可访问（如顺丰官网不需要登录即可查件）
        chainDefinition.addPathDefinition("/trace/query/**", "anon");
        // 消费者端接口：必须登录（roleType=1）
        chainDefinition.addPathDefinition("/user/**", "authc");
        // 快递员端接口：必须登录（roleType=2）
        chainDefinition.addPathDefinition("/courier/**", "authc");
        // 管理员端接口：必须登录（roleType=3）
        chainDefinition.addPathDefinition("/admin/**", "authc");
        // 其余接口：开发阶段全部放行，正式上线前按角色收紧
        chainDefinition.addPathDefinition("/**", "anon");
        return chainDefinition;
    }
}
