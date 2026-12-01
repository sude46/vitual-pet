package com.petdiary.util;

import com.petdiary.entity.User;
import jakarta.servlet.http.HttpSession;

/**
 * 会话与通用 Web 工具
 */
public final class WebUtil {

    public static final String SESSION_USER = "loginUser";
    public static final String CSRF_TOKEN = "csrfToken";

    private WebUtil() {
    }

    public static User currentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(SESSION_USER);
        return value instanceof User ? (User) value : null;
    }
}
