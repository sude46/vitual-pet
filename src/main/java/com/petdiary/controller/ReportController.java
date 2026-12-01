package com.petdiary.controller;

import com.petdiary.service.ReportService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/create")
    public String create(@RequestParam String targetType,
                         @RequestParam Long targetId,
                         @RequestParam String reason,
                         @RequestParam(defaultValue = "/square") String from,
                         HttpSession session,
                         RedirectAttributes ra) {
        Long userId = WebUtil.currentUser(session).getId();
        reportService.submit(userId, targetType, targetId, reason);
        ra.addFlashAttribute("msg", "举报已提交，管理员会尽快处理");
        String safeFrom = from != null && from.startsWith("/") ? from : "/square";
        return "redirect:" + safeFrom;
    }
}
