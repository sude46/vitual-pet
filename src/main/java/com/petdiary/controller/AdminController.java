package com.petdiary.controller;

import com.petdiary.entity.Item;
import com.petdiary.entity.PetSpecies;
import com.petdiary.entity.User;
import com.petdiary.service.CareDiaryService;
import com.petdiary.service.InnerDiaryService;
import com.petdiary.service.ItemService;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.service.ReportService;
import com.petdiary.service.SettlementService;
import com.petdiary.service.SpeciesService;
import com.petdiary.service.UploadService;
import com.petdiary.service.UserService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final int PAGE_SIZE = 8;

    private final UserService userService;
    private final SpeciesService speciesService;
    private final ItemService itemService;
    private final PetService petService;
    private final JournalService journalService;
    private final ReportService reportService;
    private final CareDiaryService careDiaryService;
    private final InnerDiaryService innerDiaryService;
    private final SettlementService settlementService;
    private final UploadService uploadService;

    public AdminController(UserService userService, SpeciesService speciesService, ItemService itemService,
                           PetService petService, JournalService journalService, ReportService reportService,
                           CareDiaryService careDiaryService, InnerDiaryService innerDiaryService,
                           SettlementService settlementService, UploadService uploadService) {
        this.userService = userService;
        this.speciesService = speciesService;
        this.itemService = itemService;
        this.petService = petService;
        this.journalService = journalService;
        this.reportService = reportService;
        this.careDiaryService = careDiaryService;
        this.innerDiaryService = innerDiaryService;
        this.settlementService = settlementService;
        this.uploadService = uploadService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("petCount", petService.count());
        model.addAttribute("pendingJournalCount", journalService.countPending());
        model.addAttribute("pendingReportCount", reportService.countPending());
        model.addAttribute("recentJournals", journalService.auditPage("PENDING", 1, 5).getList());
        return "admin/dashboard";
    }

    // ---------------- 用户 ----------------

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", userService.page(page, PAGE_SIZE));
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleStatus(id);
        ra.addFlashAttribute("msg", "用户状态已更新");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User operator = WebUtil.currentUser(session);
        userService.delete(id, operator.getId());
        ra.addFlashAttribute("msg", "用户及其宠物数据已删除");
        return "redirect:/admin/users";
    }

    // ---------------- 宠物种类 ----------------

    @GetMapping("/species")
    public String species(Model model) {
        model.addAttribute("speciesList", speciesService.listAll());
        return "admin/species";
    }

    @PostMapping("/species/save")
    public String saveSpecies(@ModelAttribute PetSpecies species,
                              @RequestParam(required = false) MultipartFile image,
                              RedirectAttributes ra) {
        if (image != null && !image.isEmpty()) {
            species.setImagePath(uploadService.saveImage(image));
        }
        if (species.getId() == null) {
            speciesService.save(species);
        } else {
            speciesService.update(species);
        }
        ra.addFlashAttribute("msg", "宠物种类已保存");
        return "redirect:/admin/species";
    }

    @PostMapping("/species/{id}/toggle")
    public String toggleSpecies(@PathVariable Long id, RedirectAttributes ra) {
        speciesService.toggle(id);
        ra.addFlashAttribute("msg", "启用状态已切换");
        return "redirect:/admin/species";
    }

    @PostMapping("/species/{id}/delete")
    public String deleteSpecies(@PathVariable Long id, RedirectAttributes ra) {
        speciesService.delete(id);
        ra.addFlashAttribute("msg", "宠物种类已删除");
        return "redirect:/admin/species";
    }

    // ---------------- 道具 ----------------

    @GetMapping("/items")
    public String items(Model model) {
        model.addAttribute("items", itemService.listAll());
        return "admin/items";
    }

    @PostMapping("/items/save")
    public String saveItem(@ModelAttribute Item item,
                           @RequestParam(required = false) MultipartFile image,
                           RedirectAttributes ra) {
        if (image != null && !image.isEmpty()) {
            item.setImagePath(uploadService.saveImage(image));
        }
        if (item.getId() == null) {
            itemService.save(item);
        } else {
            itemService.update(item);
        }
        ra.addFlashAttribute("msg", "道具已保存");
        return "redirect:/admin/items";
    }

    @PostMapping("/items/{id}/toggle")
    public String toggleItem(@PathVariable Long id, RedirectAttributes ra) {
        itemService.toggle(id);
        ra.addFlashAttribute("msg", "上架状态已切换");
        return "redirect:/admin/items";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes ra) {
        itemService.delete(id);
        ra.addFlashAttribute("msg", "道具已删除");
        return "redirect:/admin/items";
    }

    // ---------------- 心得审核 ----------------

    @GetMapping("/journals")
    public String journals(@RequestParam(defaultValue = "PENDING") String status,
                           @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", journalService.auditPage(status, page, PAGE_SIZE));
        model.addAttribute("status", status);
        return "admin/journals";
    }

    @PostMapping("/journals/{id}/audit")
    public String auditJournal(@PathVariable Long id,
                               @RequestParam(defaultValue = "false") boolean approve,
                               @RequestParam(required = false) String reason,
                               @RequestParam(defaultValue = "PENDING") String status,
                               RedirectAttributes ra) {
        journalService.audit(id, approve, reason);
        ra.addFlashAttribute("msg", approve ? "已审核通过" : "已驳回");
        return "redirect:/admin/journals?status=" + status;
    }

    @PostMapping("/journals/{id}/delete")
    public String deleteJournal(@PathVariable Long id,
                                @RequestParam(defaultValue = "PENDING") String status,
                                RedirectAttributes ra) {
        journalService.deleteAdmin(id);
        ra.addFlashAttribute("msg", "心得已删除");
        return "redirect:/admin/journals?status=" + status;
    }

    // ---------------- 举报 ----------------

    @GetMapping("/reports")
    public String reports(@RequestParam(defaultValue = "PENDING") String status,
                          @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", reportService.page(status, page, PAGE_SIZE));
        model.addAttribute("status", status);
        return "admin/reports";
    }

    @PostMapping("/reports/{id}/handle")
    public String handleReport(@PathVariable Long id,
                               @RequestParam(required = false) String note,
                               @RequestParam(defaultValue = "PENDING") String status,
                               RedirectAttributes ra) {
        reportService.handle(id, note);
        ra.addFlashAttribute("msg", "举报已处理");
        return "redirect:/admin/reports?status=" + status;
    }

    // ---------------- 宠物与日记 ----------------

    @GetMapping("/pets")
    public String pets(Model model) {
        model.addAttribute("pets", petService.listAll());
        return "admin/pets";
    }

    @PostMapping("/pets/{id}/delete")
    public String deletePet(@PathVariable Long id, RedirectAttributes ra) {
        petService.delete(id);
        ra.addFlashAttribute("msg", "宠物及其日记已删除");
        return "redirect:/admin/pets";
    }

    @GetMapping("/care-diaries")
    public String careDiaries(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", careDiaryService.pageAll(page, PAGE_SIZE));
        return "admin/care-diaries";
    }

    @PostMapping("/care-diaries/{id}/delete")
    public String deleteCareDiary(@PathVariable Long id, RedirectAttributes ra) {
        careDiaryService.delete(id);
        ra.addFlashAttribute("msg", "培养日记已删除");
        return "redirect:/admin/care-diaries";
    }

    @GetMapping("/inner-diaries")
    public String innerDiaries(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", innerDiaryService.pageAll(page, PAGE_SIZE));
        return "admin/inner-diaries";
    }

    @PostMapping("/inner-diaries/{id}/delete")
    public String deleteInnerDiary(@PathVariable Long id, RedirectAttributes ra) {
        innerDiaryService.delete(id);
        ra.addFlashAttribute("msg", "内心日记已删除");
        return "redirect:/admin/inner-diaries";
    }

    // ---------------- 演示辅助 ----------------

    @PostMapping("/settle")
    public String settleNow(RedirectAttributes ra) {
        int changed = settlementService.settleAll();
        ra.addFlashAttribute("msg", "已立即结算，发生变化的宠物数：" + changed);
        return "redirect:/admin/dashboard";
    }
}
