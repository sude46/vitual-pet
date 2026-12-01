package com.petdiary.controller;

import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final JournalService journalService;
    private final PetService petService;

    public HomeController(JournalService journalService, PetService petService) {
        this.journalService = journalService;
        this.petService = petService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("journals", journalService.square(1, 3).getList());
        model.addAttribute("pets", petService.listPublic());
        return "index";
    }
}
