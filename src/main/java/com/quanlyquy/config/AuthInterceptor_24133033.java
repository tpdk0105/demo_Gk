package com.quanlyquy.config;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.entity.User_24133033;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Kiểm tra đăng nhập bằng Session:
 * - /user/**  : phải đăng nhập với vai trò USER (Admin được chuyển về trang Admin).
 * - /admin/** : phải đăng nhập với vai trò ADMIN (User được chuyển về Dashboard của User).
 * Chưa đăng nhập thì quay về trang đăng nhập.
 */
@Component
public class AuthInterceptor_24133033 implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object attr = session == null ? null : session.getAttribute(AppConstants_24133033.SESSION_USER);
        String contextPath = request.getContextPath();

        if (!(attr instanceof User_24133033 user)) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }
        String path = request.getRequestURI().substring(contextPath.length());
        if (path.startsWith("/admin") && !user.isAdmin()) {
            response.sendRedirect(contextPath + "/user/dashboard");
            return false;
        }
        if (path.startsWith("/user") && user.isAdmin()) {
            response.sendRedirect(contextPath + "/admin/dashboard");
            return false;
        }
        return true;
    }
}
