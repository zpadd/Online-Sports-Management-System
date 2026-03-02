package com.example.common;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.exception.CustomerException;
import com.example.service.AdminService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JWTInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JWTInterceptor.class);

    @Resource
    AdminService adminService;
    @Resource
    UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求路径
        String requestURI = request.getRequestURI();
        // 定义不需要进行 JWT 验证的路径
        if ("/loginAdmin".equals(requestURI) || "/user/register".equals(requestURI)||"/loginUser".equals(requestURI)||"/admin/export".equals(requestURI)||"/user/export".equals(requestURI)||"/user/logoutUpdate".equals(requestURI)
                || requestURI.startsWith("/files/download")||requestURI.startsWith("/files/upload")||"//files/download/".equals(requestURI)
        ){
            // 如果是登录或注册路径，直接放行
            return true;
        }

        // 1. 从请求头拿到 token
        String token = request.getHeader("token");
        if (StrUtil.isEmpty(token)) {
            // 如果没拿到，就从参数里面再拿一次 token
            token = request.getParameter("token");
        }
        // 2. 认证 token
        if (StrUtil.isBlank(token)) {
            throw new CustomerException("401", "您无权限操作，未提供 token");
        }
        Admin admin = null;
        User user = null;
        try {
            // 拿到 token 的载荷数据
            String audience = JWT.decode(token).getAudience().get(0);
            String[] split = audience.split("-");
            String userId = split[0];
            String role = split[1];
            // 根据解析出的 userId 去对应的表去查询用户信息
            if ("ADMIN".equals(role)) {
                admin = adminService.selectById(userId);
            } else if ("User".equals(role)) {
                user = userService.selectById(userId);
            }
        } catch (Exception e) {
            logger.error("JWT 解析失败: {}", e.getMessage());
            throw new CustomerException("401", "您无权限操作，JWT 解析失败");
        }
        if (admin == null && user == null) {
            throw new CustomerException("401", "您无权限操作，用户信息不存在");
        }
        try {
            JWTVerifier jwtVerifier = null;
            if (admin != null) {
                jwtVerifier = JWT.require(Algorithm.HMAC256(admin.getAdminPassword())).build();
            }
            if (user != null) {
                jwtVerifier = JWT.require(Algorithm.HMAC256(user.getUserPassword())).build();
            }
            // 验证签名
            jwtVerifier.verify(token);
        } catch (Exception e) {
            logger.error("JWT 签名验证失败: {}", e.getMessage());
            throw new CustomerException("401", "您无权限操作，JWT 签名验证失败");
        }
        return true;
    }
}