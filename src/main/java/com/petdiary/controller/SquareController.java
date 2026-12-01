package com.petdiary.controller;

import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.PageResult;
import com.petdiary.entity.OwnerJournal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SquareController {

    private static final int PAGE_SIZE = 6;

    private final JournalService journalService;
    private final PetService petService;

    public SquareController(JournalService journalService, PetService petService) {
        this.journalService = journalService;
        this.petService = petService;
    }

    @GetMapping("/square")
    public String square(@RequestParam(defaultValue = "1") int page, Model model) {
        PageResult<OwnerJournal> result = journalService.square(page, PAGE_SIZE);
        model.addAttribute("page", result);
        model.addAttribute("pets", petService.listPublic());
        return "square";
    }
}
