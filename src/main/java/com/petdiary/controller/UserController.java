package com.petdiary.controller;

import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.service.UserService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User sessionUser = WebUtil.currentUser(session);
        model.addAttribute("user", userService.get(sessionUser.getId()));
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String nickname, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User sessionUser = WebUtil.currentUser(session);
        userService.updateProfile(sessionUser.getId(), nickname);
        sessionUser.setNickname(nickname.trim());
        redirectAttributes.addFlashAttribute("msg", "昵称已更新");
        return "redirect:/user/profile";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        User sessionUser = WebUtil.currentUser(session);
        try {
            userService.changePassword(sessionUser.getId(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("msg", "密码已修改，请重新登录");
            session.invalidate();
            return "redirect:/login";
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/user/profile";
        }
    }
}
