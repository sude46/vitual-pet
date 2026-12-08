package com.petdiary.controller;

import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.service.LoginAttemptService;
import com.petdiary.service.UserService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;
    private final LoginAttemptService loginAttemptService;

    public AuthController(UserService userService, LoginAttemptService loginAttemptService) {
        this.userService = userService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            @RequestParam(required = false) String registered,
                            HttpSession session, Model model) {
        if (WebUtil.currentUser(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("redirect", redirect);
        if ("1".equals(registered)) {
            model.addAttribute("message", "注册成功，请登录");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpServletRequest request, Model model) {
        String key = LoginAttemptService.key(username, request.getRemoteAddr());
        try {
            loginAttemptService.checkAllowed(key);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect);
            return "login";
        }
        try {
            User user = userService.login(username, password);
            loginAttemptService.onSuccess(key);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(WebUtil.SESSION_USER, user);
            if (user.isAdmin()) {
                return "redirect:" + (isSafe(redirect) ? redirect : "/admin/dashboard");
            }
            return "redirect:" + (isSafe(redirect) ? redirect : "/");
        } catch (BizException e) {
            loginAttemptService.onFailure(key);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (WebUtil.currentUser(session) != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String nickname,
                           HttpServletRequest request, Model model) {
        try {
            userService.register(username, password, nickname);
            User user = userService.login(username, password);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(WebUtil.SESSION_USER, user);
            return "redirect:/species";
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("nickname", nickname);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }

    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpServletRequest request, Model model) {
        String key = LoginAttemptService.key(username, request.getRemoteAddr());
        try {
            loginAttemptService.checkAllowed(key);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "admin/login";
        }
        try {
            User user = userService.login(username, password);
            if (!user.isAdmin()) {
                throw new BizException("该账号不是管理员");
            }
            loginAttemptService.onSuccess(key);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(WebUtil.SESSION_USER, user);
            return "redirect:/admin/dashboard";
        } catch (BizException e) {
            loginAttemptService.onFailure(key);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "admin/login";
        }
    }

    @GetMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/admin/login";
    }

    private boolean isSafe(String redirect) {
        return redirect != null && redirect.startsWith("/")
                && !redirect.startsWith("//") && !redirect.contains("://");
    }
}
