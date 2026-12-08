package com.petdiary.api;

import com.petdiary.entity.CareDiary;
import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.service.CareDiaryService;
import com.petdiary.service.PetService;
import com.petdiary.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;

/**
 * 宠物互动异步接口：前端局部更新属性，不整页刷新。
 * 原有表单提交仍然保留，脚本不可用时自动回退。
 */
@RestController
@RequestMapping("/api/pet")
public class PetActionApiController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PetService petService;
    private final CareDiaryService careDiaryService;

    public PetActionApiController(PetService petService, CareDiaryService careDiaryService) {
        this.petService = petService;
        this.careDiaryService = careDiaryService;
    }

    @PostMapping("/{id}/feed")
    public ApiResult<PetActionView> feed(@PathVariable Long id, HttpSession session) {
        User user = requireUser(session);
        boolean changed = petService.feed(id, user.getId());
        return ApiResult.ok(view(id, user.getId(),
                changed ? "喂食成功" : "属性已满，这次喂食没有变化", changed));
    }

    @PostMapping("/{id}/play")
    public ApiResult<PetActionView> play(@PathVariable Long id, HttpSession session) {
        User user = requireUser(session);
        boolean changed = petService.play(id, user.getId());
        return ApiResult.ok(view(id, user.getId(),
                changed ? "玩耍成功" : "属性已满，这次玩耍没有变化", changed));
    }

    @PostMapping("/{id}/item")
    public ApiResult<PetActionView> useItem(@PathVariable Long id,
                                            @RequestParam Long itemId,
                                            HttpSession session) {
        User user = requireUser(session);
        petService.useItem(id, user.getId(), itemId);
        return ApiResult.ok(view(id, user.getId(), "道具使用成功", true));
    }

    private User requireUser(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        return user;
    }

    private PetActionView view(Long petId, Long userId, String message, boolean changed) {
        Pet pet = petService.getForOwner(petId, userId);
        CareDiary diary = careDiaryService.latestByPet(petId);

        PetActionView view = new PetActionView();
        view.setChanged(changed);
        view.setPetId(pet.getId());
        view.setHunger(pet.getHunger());
        view.setMood(pet.getMood());
        view.setHealth(pet.getHealth());
        view.setExp(pet.getExp());
        view.setLevel(pet.getLevel());
        view.setIntimacy(pet.getIntimacy());
        view.setStatus(pet.getStatus());
        view.setStatusText(pet.getStatusText());
        view.setStatusCss(pet.getStatusCss());
        view.setLevelTitle(pet.getLevelTitle());
        if (changed) {
            view.setActionText(diary == null ? null : diary.getActionText());
            view.setChangeSummary(diary == null ? message : diary.getChangeSummary());
            view.setCreateTime(diary == null || diary.getCreateTime() == null
                    ? null : diary.getCreateTime().format(TIME_FORMAT));
        } else {
            view.setActionText("无变化");
            view.setChangeSummary(message);
        }
        return view;
    }
}
