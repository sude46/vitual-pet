package com.petdiary.interceptor;

import com.petdiary.entity.User;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录拦截：未登录访问受保护页面时跳转登录
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        User user = WebUtil.currentUser(session);
        if (user != null) {
            return true;
        }
        String target = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && target.startsWith(contextPath)) {
            target = target.substring(contextPath.length());
        }
        if (target.isEmpty()) {
            target = "/";
        }
        if (request.getQueryString() != null) {
            target = target + "?" + request.getQueryString();
        }
        String redirect = URLEncoder.encode(target, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/login?redirect=" + redirect);
        return false;
    }
}
