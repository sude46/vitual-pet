package com.petdiary.controller;

import com.petdiary.exception.BizException;
import com.petdiary.service.CheckinService;
import com.petdiary.service.CoinService;
import com.petdiary.service.ShopService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShopController {

    private final ShopService shopService;
    private final CoinService coinService;
    private final CheckinService checkinService;

    public ShopController(ShopService shopService, CoinService coinService,
                          CheckinService checkinService) {
        this.shopService = shopService;
        this.coinService = coinService;
        this.checkinService = checkinService;
    }

    @GetMapping("/shop")
    public String shop(HttpSession session, Model model) {
        Long userId = WebUtil.currentUser(session).getId();
        model.addAttribute("items", shopService.shopItems());
        model.addAttribute("coins", coinService.balance(userId));
        model.addAttribute("checkedIn", checkinService.checkedInToday(userId));
        model.addAttribute("logs", coinService.logs(userId, 10));
        return "shop";
    }

    @PostMapping("/shop/buy")
    public String buy(@RequestParam Long itemId, HttpSession session, RedirectAttributes ra) {
        try {
            shopService.buy(WebUtil.currentUser(session).getId(), itemId);
            ra.addFlashAttribute("msg", "购买成功，道具已放入背包");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/shop";
    }

    @PostMapping("/shop/checkin")
    public String checkin(HttpSession session, RedirectAttributes ra) {
        try {
            int reward = checkinService.checkIn(WebUtil.currentUser(session).getId());
            ra.addFlashAttribute("msg", "签到成功，获得 " + reward + " 金币");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/shop";
    }
}
