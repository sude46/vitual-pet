package com.petdiary.controller;

import com.petdiary.entity.Pet;
import com.petdiary.exception.BizException;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.PageResult;
import com.petdiary.entity.OwnerJournal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    public String square(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "1") int pp,
                         Model model) {
        PageResult<OwnerJournal> result = journalService.square(page, PAGE_SIZE);
        PageResult<Pet> petPage = petService.pagePublic(pp, PAGE_SIZE);
        model.addAttribute("page", result);
        model.addAttribute("petPage", petPage);
        model.addAttribute("pets", petPage.getList());
        return "square";
    }

    /** 公开宠物详情：只允许查看主动公开的宠物 */
    @GetMapping("/square/pet/{id}")
    public String publicPet(@PathVariable Long id, Model model) {
        Pet pet = petService.get(id);
        if (pet == null || pet.getIsPublic() == null || pet.getIsPublic() != 1) {
            throw new BizException("这只宠物还没有公开");
        }
        model.addAttribute("pet", pet);
        return "pet/public-detail";
    }
}
