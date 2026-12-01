package com.petdiary.controller;

import com.petdiary.service.HandbookService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HandbookController {

    private final HandbookService handbookService;

    public HandbookController(HandbookService handbookService) {
        this.handbookService = handbookService;
    }

    @GetMapping("/handbook")
    public String handbook(HttpSession session, Model model) {
        Long userId = WebUtil.currentUser(session).getId();
        model.addAttribute("handbook", handbookService.grouped(userId));
        return "handbook/list";
    }
}
