package com.petdiary.service.impl;

import com.petdiary.constant.Role;
import com.petdiary.entity.Item;
import com.petdiary.entity.User;
import com.petdiary.entity.UserItem;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.AchievementMapper;
import com.petdiary.mapper.CareDiaryMapper;
import com.petdiary.mapper.HandbookMapper;
import com.petdiary.mapper.InnerDiaryMapper;
import com.petdiary.mapper.ItemMapper;
import com.petdiary.mapper.OwnerJournalMapper;
import com.petdiary.mapper.PetMapper;
import com.petdiary.mapper.ReportMapper;
import com.petdiary.mapper.UserItemMapper;
import com.petdiary.mapper.UserMapper;
import com.petdiary.entity.Pet;
import com.petdiary.service.UserService;
import com.petdiary.util.PageResult;
import com.petdiary.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final int STARTER_ITEM_QUANTITY = 3;

    private final UserMapper userMapper;
    private final ItemMapper itemMapper;
    private final UserItemMapper userItemMapper;
    private final PetMapper petMapper;
    private final CareDiaryMapper careDiaryMapper;
    private final InnerDiaryMapper innerDiaryMapper;
    private final OwnerJournalMapper ownerJournalMapper;
    private final ReportMapper reportMapper;
    private final HandbookMapper handbookMapper;
    private final AchievementMapper achievementMapper;

    public UserServiceImpl(UserMapper userMapper, ItemMapper itemMapper, UserItemMapper userItemMapper,
                           PetMapper petMapper, CareDiaryMapper careDiaryMapper,
                           InnerDiaryMapper innerDiaryMapper, OwnerJournalMapper ownerJournalMapper,
                           ReportMapper reportMapper, HandbookMapper handbookMapper,
                           AchievementMapper achievementMapper) {
        this.userMapper = userMapper;
        this.itemMapper = itemMapper;
        this.userItemMapper = userItemMapper;
        this.petMapper = petMapper;
        this.careDiaryMapper = careDiaryMapper;
        this.innerDiaryMapper = innerDiaryMapper;
        this.ownerJournalMapper = ownerJournalMapper;
        this.reportMapper = reportMapper;
        this.handbookMapper = handbookMapper;
        this.achievementMapper = achievementMapper;
    }

    @Override
    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new BizException("请输入用户名和密码");
        }
        User user = userMapper.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("该账号已被禁用，请联系管理员");
        }
        if (PasswordUtil.needsUpgrade(user.getPassword())) {
            userMapper.updatePassword(user.getId(), PasswordUtil.encode(rawPassword));
        }
        return user;
    }

    @Override
    public User get(Long id) {
        return userMapper.findById(id);
    }

    @Override
    @Transactional
    public void register(String username, String rawPassword, String nickname) {
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new BizException("用户名需为 3-20 位字母、数字或下划线");
        }
        validatePassword(rawPassword, "密码");
        String name = username.trim();
        if (userMapper.findByUsername(name) != null) {
            throw new BizException("用户名已被占用");
        }
        User user = new User();
        user.setUsername(name);
        user.setPassword(PasswordUtil.encode(rawPassword));
        String nick = nickname == null || nickname.isBlank() ? name : nickname.trim();
        if (nick.length() > 20) {
            throw new BizException("昵称不能超过 20 个字符");
        }
        user.setNickname(nick);
        user.setRole(Role.USER);
        user.setStatus(1);
        userMapper.insert(user);
        grantStarterItems(user.getId());
    }

    /** 密码长度 6-64 位，且不超过 BCrypt 可处理的 72 字节 */
    private void validatePassword(String password, String label) {
        if (password == null || password.length() < 6) {
            throw new BizException(label + "不能少于 6 位");
        }
        if (password.length() > 64 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BizException(label + "过长，请控制在 64 个字符以内");
        }
    }

    private void grantStarterItems(Long userId) {
        List<Item> items = itemMapper.findOnShelf();
        int granted = 0;
        for (Item item : items) {
            if (granted >= 2) {
                break;
            }
            if (userItemMapper.findOne(userId, item.getId()) == null) {
                UserItem userItem = new UserItem();
                userItem.setUserId(userId);
                userItem.setItemId(item.getId());
                userItem.setQuantity(STARTER_ITEM_QUANTITY);
                userItemMapper.insert(userItem);
                granted++;
            }
        }
    }

    @Override
    public void updateProfile(Long userId, String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new BizException("昵称不能为空");
        }
        if (nickname.trim().length() > 20) {
            throw new BizException("昵称不能超过 20 个字符");
        }
        userMapper.updateProfile(userId, nickname.trim());
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        validatePassword(newPassword, "新密码");
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        userMapper.updatePassword(userId, PasswordUtil.encode(newPassword));
    }

    @Override
    public PageResult<User> page(int page, int size) {
        long total = userMapper.count();
        List<User> list = userMapper.findPage(PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public void toggleStatus(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.isAdmin()) {
            throw new BizException("不能禁用管理员账号");
        }
        userMapper.updateStatus(id, user.getStatus() != null && user.getStatus() == 1 ? 0 : 1);
    }

    @Override
    @Transactional
    public void delete(Long id, Long operatorId) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.isAdmin()) {
            throw new BizException("不能删除管理员账号");
        }
        if (id.equals(operatorId)) {
            throw new BizException("不能删除当前登录账号");
        }
        // 先清理举报，子查询依赖宠物和心得仍然存在
        reportMapper.deleteByReporter(id);
        reportMapper.deleteByUserTargets(id);
        List<Pet> pets = petMapper.findByOwner(id);
        for (Pet pet : pets) {
            careDiaryMapper.deleteByPet(pet.getId());
            innerDiaryMapper.deleteByPet(pet.getId());
            ownerJournalMapper.deleteByPet(pet.getId());
            petMapper.deleteById(pet.getId());
        }
        userItemMapper.deleteByUser(id);
        handbookMapper.deleteByUser(id);
        achievementMapper.deleteByUser(id);
        userMapper.deleteById(id);
    }

    @Override
    public long count() {
        return userMapper.count();
    }
}
