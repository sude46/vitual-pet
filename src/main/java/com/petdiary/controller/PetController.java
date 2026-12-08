package com.petdiary.controller;

import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.service.CareDiaryService;
import com.petdiary.service.InnerDiaryService;
import com.petdiary.service.ItemService;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.PageResult;
import com.petdiary.util.WebUtil;
import com.petdiary.entity.CareDiary;
import com.petdiary.model.PetCatalog;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pet")
public class PetController {

    private static final int PAGE_SIZE = 6;

    private final PetService petService;
    private final CareDiaryService careDiaryService;
    private final InnerDiaryService innerDiaryService;
    private final JournalService journalService;
    private final ItemService itemService;

    public PetController(PetService petService, CareDiaryService careDiaryService,
                         InnerDiaryService innerDiaryService, JournalService journalService,
                         ItemService itemService) {
        this.petService = petService;
        this.careDiaryService = careDiaryService;
        this.innerDiaryService = innerDiaryService;
        this.journalService = journalService;
        this.itemService = itemService;
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        model.addAttribute("pets", petService.myPets(user.getId()));
        model.addAttribute("maxPets", PetService.MAX_PETS);
        return "pet/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @RequestParam(defaultValue = "care") String tab,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                         @RequestParam(required = false) String react,
                         HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        Pet pet = petService.getForOwner(id, user.getId());
        PageResult<CareDiary> carePage = careDiaryService.pageByPet(id, page, PAGE_SIZE);
        List<CareDiary> dateDiaries = date == null ? null : careDiaryService.listByDate(id, date);

        model.addAttribute("pet", pet);
        model.addAttribute("tab", tab);
        model.addAttribute("react", react == null ? "" : react);
        model.addAttribute("carePage", carePage);
        model.addAttribute("dateDiaries", dateDiaries);
        model.addAttribute("date", date);
        model.addAttribute("innerPage", innerDiaryService.pageByPet(id, page, PAGE_SIZE));
        model.addAttribute("journals", journalService.mineByPet(user.getId(), id));
        model.addAttribute("items", itemService.userItems(user.getId()));
        model.addAttribute("catalogAccessories", PetCatalog.ACCESSORIES);
        model.addAttribute("catalogCollars", PetCatalog.COLLARS);
        model.addAttribute("catalogProps", PetCatalog.PROPS);
        return "pet/detail";
    }

    @PostMapping("/{id}/feed")
    public String feed(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        boolean changed = petService.feed(id, WebUtil.currentUser(session).getId());
        ra.addFlashAttribute("msg", changed ? "喂食成功" : "属性已满，这次喂食没有变化");
        return "redirect:/pet/" + id + "?tab=care&react=feed";
    }

    @PostMapping("/{id}/play")
    public String play(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        boolean changed = petService.play(id, WebUtil.currentUser(session).getId());
        ra.addFlashAttribute("msg", changed ? "玩耍成功" : "属性已满，这次玩耍没有变化");
        return "redirect:/pet/" + id + "?tab=care&react=play";
    }

    @PostMapping("/{id}/item")
    public String useItem(@PathVariable Long id, @RequestParam Long itemId,
                          HttpSession session, RedirectAttributes ra) {
        petService.useItem(id, WebUtil.currentUser(session).getId(), itemId);
        ra.addFlashAttribute("msg", "道具使用成功");
        return "redirect:/pet/" + id + "?tab=care&react=item";
    }

    @PostMapping("/{id}/remark")
    public String remark(@PathVariable Long id, @RequestParam Long diaryId,
                         @RequestParam(required = false) String remark,
                         HttpSession session, RedirectAttributes ra) {
        careDiaryService.addRemark(diaryId, WebUtil.currentUser(session).getId(), remark);
        ra.addFlashAttribute("msg", "备注已保存");
        return "redirect:/pet/" + id + "?tab=care";
    }

    @PostMapping("/{id}/public")
    public String togglePublic(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        petService.togglePublic(id, WebUtil.currentUser(session).getId());
        ra.addFlashAttribute("msg", "公开状态已更新");
        return "redirect:/pet/" + id + "?tab=journals";
    }

    @PostMapping("/{id}/room")
    public String room(@PathVariable Long id, @RequestParam String theme,
                       HttpSession session, RedirectAttributes ra) {
        petService.updateRoomTheme(id, WebUtil.currentUser(session).getId(), theme);
        ra.addFlashAttribute("msg", "小屋布置已更新");
        return "redirect:/pet/" + id;
    }

    @PostMapping("/{id}/dress")
    public String dress(@PathVariable Long id,
                        @RequestParam(required = false) String[] accessory,
                        @RequestParam(required = false) String collar,
                        @RequestParam(required = false) String[] props,
                        HttpSession session, RedirectAttributes ra) {
        petService.updateDress(id, WebUtil.currentUser(session).getId(), accessory, collar, props);
        ra.addFlashAttribute("msg", "装扮已保存");
        return "redirect:/pet/" + id;
    }
}
