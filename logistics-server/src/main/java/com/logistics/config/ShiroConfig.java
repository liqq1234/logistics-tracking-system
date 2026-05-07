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
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.util.StringUtils;

import javax.servlet.Filter;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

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
        // 注入自定义 Session 管理器
        securityManager.setSessionManager(sessionManager());
        return securityManager;
    }

    /**
     * 自定义 Session 管理器：禁用 Cookie，支持从请求头读取 Session ID
     */
    @Bean
    public DefaultWebSessionManager sessionManager() {
        DefaultWebSessionManager sessionManager = new DefaultWebSessionManager() {
            @Override
            protected Serializable getSessionId(ServletRequest request, ServletResponse response) {
                // 优先从 X-Auth-Token 请求头获取 Session ID
                String id = WebUtils.toHttp(request).getHeader("X-Auth-Token");
                if (StringUtils.hasText(id)) {
                    return id;
                }
                return super.getSessionId(request, response);
            }
        };
        // 关键：禁用 Cookie 存储 Session ID，完全依赖请求头
        sessionManager.setSessionIdCookieEnabled(false);
        sessionManager.setSessionIdUrlRewritingEnabled(false);
        return sessionManager;
    }

    /**
     * 自定义拦截器，处理 AJAX 请求未登录时的 302 重定向问题
     */
    public class CustomAjaxAuthFilter extends FormAuthenticationFilter {
        @Override
        protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
            HttpServletRequest req = (HttpServletRequest) request;
            HttpServletResponse res = (HttpServletResponse) response;
            res.setStatus(401);
            res.setContentType("application/json;charset=utf-8");
            PrintWriter out = res.getWriter();
            out.println("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
            out.flush();
            out.close();
            return false;
        }
    }

    /**
     * Shiro 过滤链配置：控制路由访问权限
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(DefaultWebSecurityManager securityManager) {
        ShiroFilterFactoryBean factoryBean = new ShiroFilterFactoryBean();
        factoryBean.setSecurityManager(securityManager);

        // 注入自定义的 authc 过滤器
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("authc", new CustomAjaxAuthFilter());
        factoryBean.setFilters(filters);

        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        // 登录、登出、未授权回调接口：任何人可访问
        filterChainDefinitionMap.put("/auth/**", "anon");
        // 物流轨迹公开查询：任何人可访问
        filterChainDefinitionMap.put("/trace/query/**", "anon");
        // 各端接口：必须登录
        filterChainDefinitionMap.put("/user/**", "authc");
        filterChainDefinitionMap.put("/courier/**", "authc");
        filterChainDefinitionMap.put("/admin/**", "authc");
        // 其余接口全部放行
        filterChainDefinitionMap.put("/**", "anon");

        factoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return factoryBean;
    }
}
