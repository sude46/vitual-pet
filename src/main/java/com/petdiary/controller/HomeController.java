package com.petdiary.controller;

import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Controller
public class HomeController {

    private final JournalService journalService;
    private final PetService petService;

    public HomeController(JournalService journalService, PetService petService) {
        this.journalService = journalService;
        this.petService = petService;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        model.addAttribute("journals", journalService.square(1, 3).getList());
        List<Pet> publicPets = petService.pagePublic(1, 6).getList();
        model.addAttribute("pets", publicPets);
        model.addAttribute("heroPet", pickHeroPet(session, publicPets));
        return "index";
    }

    /** 登录后展示自己最近互动的宠物；未登录时随机挑一只公开宠物。 */
    private Pet pickHeroPet(HttpSession session, List<Pet> publicPets) {
        User user = WebUtil.currentUser(session);
        if (user != null) {
            List<Pet> mine = petService.myPets(user.getId());
            if (!mine.isEmpty()) {
                return mine.stream()
                        .filter(p -> p.getLastInteractTime() != null)
                        .max(Comparator.comparing(Pet::getLastInteractTime))
                        .orElse(mine.get(0));
            }
        }
        if (publicPets.isEmpty()) {
            return null;
        }
        return publicPets.get(ThreadLocalRandom.current().nextInt(publicPets.size()));
    }
}
