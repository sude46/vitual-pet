package com.petdiary.service.impl;

import com.petdiary.constant.DiaryAction;
import com.petdiary.entity.CareDiary;
import com.petdiary.entity.Item;
import com.petdiary.entity.Pet;
import com.petdiary.entity.PetSpecies;
import com.petdiary.entity.UserItem;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.CareDiaryMapper;
import com.petdiary.mapper.InnerDiaryMapper;
import com.petdiary.mapper.ItemMapper;
import com.petdiary.mapper.OwnerJournalMapper;
import com.petdiary.mapper.PetMapper;
import com.petdiary.mapper.PetSpeciesMapper;
import com.petdiary.mapper.ReportMapper;
import com.petdiary.mapper.UserItemMapper;
import com.petdiary.model.PetCatalog;
import com.petdiary.service.CoinService;
import com.petdiary.service.HandbookService;
import com.petdiary.service.PetService;
import com.petdiary.util.PageResult;
import com.petdiary.util.StatusUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PetServiceImpl implements PetService {

    private final PetMapper petMapper;
    private final PetSpeciesMapper speciesMapper;
    private final ItemMapper itemMapper;
    private final UserItemMapper userItemMapper;
    private final CareDiaryMapper careDiaryMapper;
    private final InnerDiaryMapper innerDiaryMapper;
    private final OwnerJournalMapper ownerJournalMapper;
    private final HandbookService handbookService;
    private final ReportMapper reportMapper;
    private final CoinService coinService;

    public PetServiceImpl(PetMapper petMapper, PetSpeciesMapper speciesMapper, ItemMapper itemMapper,
                          UserItemMapper userItemMapper, CareDiaryMapper careDiaryMapper,
                          InnerDiaryMapper innerDiaryMapper, OwnerJournalMapper ownerJournalMapper,
                          HandbookService handbookService, ReportMapper reportMapper,
                          CoinService coinService) {
        this.petMapper = petMapper;
        this.speciesMapper = speciesMapper;
        this.itemMapper = itemMapper;
        this.userItemMapper = userItemMapper;
        this.careDiaryMapper = careDiaryMapper;
        this.innerDiaryMapper = innerDiaryMapper;
        this.ownerJournalMapper = ownerJournalMapper;
        this.handbookService = handbookService;
        this.reportMapper = reportMapper;
        this.coinService = coinService;
    }

    @Override
    public List<Pet> myPets(Long userId) {
        return petMapper.findByOwner(userId);
    }

    @Override
    @Transactional
    public Pet adopt(Long userId, Long speciesId, String nickname) {
        if (petMapper.countByOwner(userId) >= MAX_PETS) {
            throw new BizException("每人最多领养 " + MAX_PETS + " 只宠物");
        }
        PetSpecies species = speciesMapper.findById(speciesId);
        if (species == null || species.getEnabled() == null || species.getEnabled() != 1) {
            throw new BizException("该宠物种类不存在或已停用");
        }
        String name = nickname == null || nickname.isBlank() ? species.getName() : nickname.trim();
        if (name.length() > 20) {
            throw new BizException("宠物昵称不能超过 20 个字符");
        }
        LocalDateTime now = LocalDateTime.now();
        Pet pet = new Pet();
        pet.setOwnerId(userId);
        pet.setSpeciesId(speciesId);
        pet.setNickname(name);
        pet.setHunger(species.getInitHunger());
        pet.setMood(species.getInitMood());
        pet.setHealth(species.getInitHealth());
        pet.setExp(0);
        pet.setLevel(1);
        pet.setIntimacy(5);
        pet.setRoomTheme("cream");
        pet.setAccessory("");
        pet.setCollarColor("peach");
        pet.setRoomProps("");
        pet.setStatus(StatusUtil.derive(species.getInitHunger(), species.getInitMood(), species.getInitHealth()));
        pet.setLastInteractTime(now);
        pet.setLastSettleTime(now);
        pet.setIsPublic(0);
        petMapper.insert(pet);

        CareDiary diary = new CareDiary();
        diary.setPetId(pet.getId());
        diary.setUserId(userId);
        diary.setActionType(DiaryAction.ADOPT);
        diary.setChangeSummary("领养了" + species.getName() + "，初始属性 "
                + species.getInitHunger() + "/" + species.getInitMood() + "/" + species.getInitHealth());
        diary.setRemark(null);
        careDiaryMapper.insert(diary);

        handbookService.record(userId, "SPECIES", String.valueOf(speciesId));
        handbookService.record(userId, "STATUS", pet.getStatus());
        return pet;
    }

    @Override
    public Pet getForOwner(Long petId, Long userId) {
        Pet pet = petMapper.findById(petId);
        if (pet == null) {
            throw new BizException("宠物不存在");
        }
        if (!pet.getOwnerId().equals(userId)) {
            throw new BizException("无权操作他人的宠物");
        }
        return pet;
    }

    @Override
    public Pet get(Long petId) {
        Pet pet = petMapper.findById(petId);
        if (pet == null) {
            throw new BizException("宠物不存在");
        }
        return pet;
    }

    @Override
    @Transactional
    public boolean feed(Long petId, Long userId) {
        Pet pet = getForOwner(petId, userId);
        int h = pet.getHunger(), m = pet.getMood(), s = pet.getHealth();
        String summary = applyChange(pet, 15, 2, 5);
        if (!isEffective(pet, h, m, s)) {
            return false;
        }
        afterInteract(pet);
        saveCareDiary(pet, userId, DiaryAction.FEED, null, summary, null);
        coinService.earnForInteraction(userId);
        return true;
    }

    @Override
    @Transactional
    public boolean play(Long petId, Long userId) {
        Pet pet = getForOwner(petId, userId);
        int h = pet.getHunger(), m = pet.getMood(), s = pet.getHealth();
        String summary = applyChange(pet, -5, 15, -2);
        if (!isEffective(pet, h, m, s)) {
            return false;
        }
        afterInteract(pet);
        saveCareDiary(pet, userId, DiaryAction.PLAY, null, summary, null);
        coinService.earnForInteraction(userId);
        return true;
    }

    @Override
    @Transactional
    public void useItem(Long petId, Long userId, Long itemId) {
        Pet pet = getForOwner(petId, userId);
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new BizException("该道具不存在");
        }
        UserItem owned = userItemMapper.findOne(userId, itemId);
        if (owned == null || owned.getQuantity() == null || owned.getQuantity() < 1) {
            throw new BizException("你没有该道具了");
        }
        int h = pet.getHunger(), m = pet.getMood(), s = pet.getHealth();
        if (!willChange(h, m, s, item.getHungerDelta(), item.getMoodDelta(), item.getHealthDelta())) {
            throw new BizException("宠物属性已满，暂时不需要使用该道具");
        }
        int affected = userItemMapper.decrease(userId, itemId, 1);
        if (affected != 1) {
            throw new BizException("道具数量不足");
        }
        String summary = applyChange(pet, item.getHungerDelta(), item.getMoodDelta(), item.getHealthDelta());
        afterInteract(pet);
        saveCareDiary(pet, userId, DiaryAction.ITEM, itemId, item.getName() + "：" + summary, null);
        handbookService.record(userId, "ITEM", String.valueOf(itemId));
        coinService.earnForInteraction(userId);
    }

    /** 应用属性变化并返回变化摘要 */
    private String applyChange(Pet pet, int hungerDelta, int moodDelta, int healthDelta) {
        int beforeHunger = pet.getHunger();
        int beforeMood = pet.getMood();
        int beforeHealth = pet.getHealth();
        pet.setHunger(StatusUtil.clamp(beforeHunger + hungerDelta));
        pet.setMood(StatusUtil.clamp(beforeMood + moodDelta));
        pet.setHealth(StatusUtil.clamp(beforeHealth + healthDelta));
        int dh = pet.getHunger() - beforeHunger;
        int dm = pet.getMood() - beforeMood;
        int dsh = pet.getHealth() - beforeHealth;
        return "饥饿 " + signed(dh) + "，心情 " + signed(dm) + "，健康 " + signed(dsh);
    }

    private boolean isEffective(Pet pet, int beforeHunger, int beforeMood, int beforeHealth) {
        return beforeHunger != pet.getHunger()
                || beforeMood != pet.getMood()
                || beforeHealth != pet.getHealth();
    }

    private boolean willChange(int hunger, int mood, int health,
                               int hungerDelta, int moodDelta, int healthDelta) {
        return StatusUtil.clamp(hunger + hungerDelta) != hunger
                || StatusUtil.clamp(mood + moodDelta) != mood
                || StatusUtil.clamp(health + healthDelta) != health;
    }

    private String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }

    private void afterInteract(Pet pet) {
        pet.setStatus(StatusUtil.derive(pet.getHunger(), pet.getMood(), pet.getHealth()));
        pet.setLastInteractTime(LocalDateTime.now());
        if (pet.getLastSettleTime() == null) {
            pet.setLastSettleTime(LocalDateTime.now());
        }
        gainGrowth(pet);
        petMapper.updateAttributes(pet);
        handbookService.record(pet.getOwnerId(), "STATUS", pet.getStatus());
    }

    /** 每次互动获得经验与亲密度，经验够则提升等级 */
    private void gainGrowth(Pet pet) {
        int level = pet.getLevel() == null || pet.getLevel() < 1 ? 1 : pet.getLevel();
        int exp = (pet.getExp() == null ? 0 : pet.getExp()) + 12;
        while (exp >= expNeed(level)) {
            exp -= expNeed(level);
            level++;
        }
        pet.setLevel(level);
        pet.setExp(exp);
        int intimacy = (pet.getIntimacy() == null ? 0 : pet.getIntimacy()) + 3;
        pet.setIntimacy(Math.min(9999, intimacy));
    }

    private int expNeed(int level) {
        return 60 + (level - 1) * 30;
    }

    private void saveCareDiary(Pet pet, Long userId, String actionType, Long itemId,
                               String summary, String remark) {
        CareDiary diary = new CareDiary();
        diary.setPetId(pet.getId());
        diary.setUserId(userId);
        diary.setActionType(actionType);
        diary.setItemId(itemId);
        diary.setChangeSummary(summary);
        diary.setRemark(remark);
        careDiaryMapper.insert(diary);
    }

    @Override
    public void togglePublic(Long petId, Long userId) {
        Pet pet = getForOwner(petId, userId);
        petMapper.updatePublic(petId, pet.getIsPublic() != null && pet.getIsPublic() == 1 ? 0 : 1);
    }

    @Override
    public void updateRoomTheme(Long petId, Long userId, String theme) {
        getForOwner(petId, userId);
        if (!"cream".equals(theme) && !"forest".equals(theme) && !"night".equals(theme)) {
            throw new BizException("小屋主题不合法");
        }
        petMapper.updateRoomTheme(petId, theme);
    }

    private static final java.util.Set<String> PROPS = PetCatalog.propKeys();

    @Override
    public void updateDress(Long petId, Long userId, String[] accessories, String collar, String[] props) {
        getForOwner(petId, userId);
        String col = collar == null ? "peach" : collar;
        if (!PetCatalog.collarKeys().contains(col)) {
            throw new BizException("项圈颜色不合法");
        }
        java.util.List<String> accList = new java.util.ArrayList<>();
        if (accessories != null) {
            for (String raw : accessories) {
                if (raw == null) {
                    continue;
                }
                for (String code : raw.split(",")) {
                    String acc = code.trim();
                    if (acc.isEmpty() || "none".equals(acc) || accList.contains(acc)) {
                        continue;
                    }
                    if (!PetCatalog.accessoryKeys().contains(acc)) {
                        throw new BizException("装饰不合法");
                    }
                    accList.add(acc);
                }
            }
        }
        if (accList.size() > 4) {
            throw new BizException("每只宠物最多佩戴 4 件装饰");
        }
        StringBuilder sb = new StringBuilder();
        if (props != null) {
            for (String raw : props) {
                if (raw == null) {
                    continue;
                }
                for (String p : raw.split(",")) {
                    if (PROPS.contains(p) && sb.indexOf(p) < 0) {
                        if (sb.length() > 0) {
                            sb.append(',');
                        }
                        sb.append(p);
                    }
                }
            }
        }
        petMapper.updateDress(petId, String.join(",", accList), col, sb.toString());
    }

    @Override
    public List<Pet> listAll() {
        return petMapper.findAllWithOwner();
    }

    @Override
    public List<Pet> listPublic() {
        return petMapper.findPublic();
    }

    @Override
    public PageResult<Pet> pagePublic(int page, int size) {
        long total = petMapper.countPublic();
        List<Pet> list = petMapper.findPublicPage(PageResult.offset(page, size), Math.max(1, size));
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public List<Pet> topByIntimacy(int limit) {
        return petMapper.findTopByIntimacy(limit);
    }

    @Override
    @Transactional
    public void delete(Long petId) {
        reportMapper.deleteByPetTargets(petId);
        careDiaryMapper.deleteByPet(petId);
        innerDiaryMapper.deleteByPet(petId);
        ownerJournalMapper.deleteByPet(petId);
        petMapper.deleteById(petId);
    }

    @Override
    public long count() {
        return petMapper.count();
    }
}
