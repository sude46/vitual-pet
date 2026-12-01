package com.petdiary.controller;

import com.petdiary.entity.OwnerJournal;
import com.petdiary.entity.User;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.PageResult;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/journal")
public class JournalController {

    private static final int PAGE_SIZE = 6;

    private final JournalService journalService;
    private final PetService petService;

    public JournalController(JournalService journalService, PetService petService) {
        this.journalService = journalService;
        this.petService = petService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page, HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        PageResult<OwnerJournal> result = journalService.mine(user.getId(), page, PAGE_SIZE);
        model.addAttribute("page", result);
        return "journal/list";
    }

    @GetMapping("/new")
    public String createPage(@RequestParam(required = false) Long petId, HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        model.addAttribute("pets", petService.myPets(user.getId()));
        model.addAttribute("petId", petId);
        model.addAttribute("journal", null);
        return "journal/form";
    }

    @PostMapping("/create")
    public String create(@RequestParam Long petId,
                         @RequestParam String title,
                         @RequestParam String content,
                         @RequestParam(required = false) Integer isPublic,
                         HttpSession session, RedirectAttributes ra) {
        User user = WebUtil.currentUser(session);
        journalService.create(user.getId(), petId, title, content, isPublic);
        ra.addFlashAttribute("msg", "心得已保存" + (isPublic != null && isPublic == 1 ? "，等待管理员审核" : ""));
        return "redirect:/journal/list";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        OwnerJournal journal = journalService.getOwned(id, user.getId());
        model.addAttribute("journal", journal);
        model.addAttribute("pets", petService.myPets(user.getId()));
        model.addAttribute("petId", journal.getPetId());
        return "journal/form";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id,
                         @RequestParam Long petId,
                         @RequestParam String title,
                         @RequestParam String content,
                         @RequestParam(required = false) Integer isPublic,
                         HttpSession session, RedirectAttributes ra) {
        User user = WebUtil.currentUser(session);
        journalService.update(id, user.getId(), title, content, isPublic);
        ra.addFlashAttribute("msg", "心得已更新");
        return "redirect:/journal/list";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = WebUtil.currentUser(session);
        journalService.delete(id, user.getId());
        ra.addFlashAttribute("msg", "心得已删除");
        return "redirect:/journal/list";
    }
}
