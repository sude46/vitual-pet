package com.petdiary.filter;

import com.petdiary.util.WebUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 简易 CSRF Token：每个会话一个 token，表单提交时校验 _csrf 参数。
 */
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 静态资源不创建会话、不校验 Token，避免每个 CSS/JS/图片请求都产生会话
        String path = req.getRequestURI();
        String contextPath = req.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        if (path.startsWith("/static/") || path.startsWith("/uploads/") || "/favicon.ico".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(true);

        String token = (String) session.getAttribute(WebUtil.CSRF_TOKEN);
        if (token == null) {
            byte[] bytes = new byte[16];
            RANDOM.nextBytes(bytes);
            token = HexFormat.of().formatHex(bytes);
            session.setAttribute(WebUtil.CSRF_TOKEN, token);
        }
        req.setAttribute(WebUtil.CSRF_TOKEN, token);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String submitted = req.getHeader("X-CSRF-Token");
            if (submitted == null || submitted.isBlank()) {
                submitted = req.getParameter("_csrf");
            }
            if (submitted == null || !MessageDigest.isEqual(
                    token.getBytes(StandardCharsets.UTF_8), submitted.getBytes(StandardCharsets.UTF_8))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "表单校验失败，请刷新页面后重试");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
