package com.petdiary.interceptor;

import com.petdiary.entity.User;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员权限拦截：普通用户访问 /admin/** 一律拒绝
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        User user = WebUtil.currentUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return false;
        }
        if (!user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/?error=noPermission");
            return false;
        }
        return true;
    }
}
