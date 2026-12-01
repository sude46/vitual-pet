package com.petdiary.controller;

import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.service.PetService;
import com.petdiary.service.SpeciesService;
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
@RequestMapping("/species")
public class SpeciesController {

    private final SpeciesService speciesService;
    private final PetService petService;

    public SpeciesController(SpeciesService speciesService, PetService petService) {
        this.speciesService = speciesService;
        this.petService = petService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        model.addAttribute("speciesList", speciesService.listEnabled());
        model.addAttribute("myPetCount", petService.myPets(user.getId()).size());
        model.addAttribute("maxPets", PetService.MAX_PETS);
        return "species/list";
    }

    @PostMapping("/adopt")
    public String adopt(@RequestParam Long speciesId,
                        @RequestParam(required = false) String nickname,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        Pet pet = petService.adopt(user.getId(), speciesId, nickname);
        redirectAttributes.addFlashAttribute("msg", "领养成功，欢迎 " + pet.getNickname());
        return "redirect:/pet/" + pet.getId();
    }
}
