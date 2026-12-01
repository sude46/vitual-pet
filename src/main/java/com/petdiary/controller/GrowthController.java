package com.petdiary.controller;

import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.service.AchievementService;
import com.petdiary.service.PetService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class GrowthController {

    private final AchievementService achievementService;
    private final PetService petService;

    public GrowthController(AchievementService achievementService, PetService petService) {
        this.achievementService = achievementService;
        this.petService = petService;
    }

    @GetMapping("/achievements")
    public String achievements(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        Map<String, Integer> stats = achievementService.refresh(user.getId());
        model.addAttribute("stats", stats);
        model.addAttribute("achievements", achievementService.listForUser(user.getId()));
        model.addAttribute("pets", petService.myPets(user.getId()));
        return "achievements";
    }

    @GetMapping("/ranking")
    public String ranking(HttpSession session, HttpServletResponse response, Model model) {
        // 排行榜每次请求都查数据库，禁止浏览器缓存旧排名
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        List<Pet> top = petService.topByIntimacy(20);
        model.addAttribute("top", top == null ? Collections.emptyList() : top);

        User user = WebUtil.currentUser(session);
        if (user != null) {
            List<Pet> privatePets = new ArrayList<>();
            for (Pet pet : petService.myPets(user.getId())) {
                if (pet.getIsPublic() == null || pet.getIsPublic() != 1) {
                    privatePets.add(pet);
                }
            }
            model.addAttribute("privatePets", privatePets);
        }
        return "ranking";
    }
}
