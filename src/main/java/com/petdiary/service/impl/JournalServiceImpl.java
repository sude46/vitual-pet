package com.petdiary.service.impl;

import com.petdiary.constant.AuditStatus;
import com.petdiary.entity.OwnerJournal;
import com.petdiary.entity.Pet;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.OwnerJournalMapper;
import com.petdiary.mapper.PetMapper;
import com.petdiary.mapper.ReportMapper;
import com.petdiary.service.JournalService;
import com.petdiary.util.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JournalServiceImpl implements JournalService {

    private final OwnerJournalMapper journalMapper;
    private final PetMapper petMapper;
    private final ReportMapper reportMapper;

    public JournalServiceImpl(OwnerJournalMapper journalMapper, PetMapper petMapper,
                              ReportMapper reportMapper) {
        this.journalMapper = journalMapper;
        this.petMapper = petMapper;
        this.reportMapper = reportMapper;
    }

    @Override
    public PageResult<OwnerJournal> mine(Long userId, int page, int size) {
        long total = journalMapper.countByUser(userId);
        List<OwnerJournal> list = journalMapper.findByUser(userId, PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public List<OwnerJournal> mineByPet(Long userId, Long petId) {
        return journalMapper.findByUserAndPet(userId, petId);
    }

    @Override
    public OwnerJournal getOwned(Long id, Long userId) {
        OwnerJournal journal = journalMapper.findById(id);
        if (journal == null) {
            throw new BizException("心得不存在");
        }
        if (!journal.getUserId().equals(userId)) {
            throw new BizException("无权查看或修改他人的心得");
        }
        return journal;
    }

    @Override
    @Transactional
    public void create(Long userId, Long petId, String title, String content, Integer isPublic) {
        validate(title, content);
        checkPetOwnership(petId, userId);
        OwnerJournal journal = new OwnerJournal();
        journal.setUserId(userId);
        journal.setPetId(petId);
        journal.setTitle(title.trim());
        journal.setContent(content.trim());
        boolean pub = isPublic != null && isPublic == 1;
        journal.setIsPublic(pub ? 1 : 0);
        journal.setAuditStatus(pub ? AuditStatus.PENDING : AuditStatus.PRIVATE);
        journal.setRejectReason(null);
        journalMapper.insert(journal);
    }

    @Override
    @Transactional
    public void update(Long id, Long userId, String title, String content, Integer isPublic) {
        validate(title, content);
        OwnerJournal journal = getOwned(id, userId);
        boolean pub = isPublic != null && isPublic == 1;
        journal.setTitle(title.trim());
        journal.setContent(content.trim());
        journal.setIsPublic(pub ? 1 : 0);
        journal.setAuditStatus(pub ? AuditStatus.PENDING : AuditStatus.PRIVATE);
        journal.setRejectReason(null);
        journalMapper.update(journal);
    }

    private void validate(String title, String content) {
        if (title == null || title.isBlank()) {
            throw new BizException("标题不能为空");
        }
        if (title.trim().length() > 100) {
            throw new BizException("标题不能超过 100 个字符");
        }
        if (content == null || content.isBlank()) {
            throw new BizException("正文不能为空");
        }
        if (content.length() > 5000) {
            throw new BizException("正文不能超过 5000 个字符");
        }
    }

    private void checkPetOwnership(Long petId, Long userId) {
        Pet pet = petMapper.findById(petId);
        if (pet == null) {
            throw new BizException("宠物不存在");
        }
        if (!pet.getOwnerId().equals(userId)) {
            throw new BizException("只能为自己的宠物写心得");
        }
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        getOwned(id, userId);
        reportMapper.deleteByTarget("JOURNAL", id);
        journalMapper.deleteById(id);
    }

    @Override
    public PageResult<OwnerJournal> square(int page, int size) {
        long total = journalMapper.countApprovedPublic();
        List<OwnerJournal> list = journalMapper.findApprovedPublic(PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public PageResult<OwnerJournal> auditPage(String status, int page, int size) {
        String queryStatus = status == null || status.isBlank() ? null : status;
        long total = queryStatus == null ? countPendingLike() : journalMapper.countByAuditStatus(queryStatus);
        List<OwnerJournal> list = journalMapper.findForAudit(queryStatus, PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    private long countPendingLike() {
        long privateCount = journalMapper.countByAuditStatus(AuditStatus.PRIVATE);
        long pending = journalMapper.countByAuditStatus(AuditStatus.PENDING);
        long approved = journalMapper.countByAuditStatus(AuditStatus.APPROVED);
        long rejected = journalMapper.countByAuditStatus(AuditStatus.REJECTED);
        return privateCount + pending + approved + rejected;
    }

    @Override
    public void audit(Long id, boolean approve, String reason) {
        OwnerJournal journal = journalMapper.findById(id);
        if (journal == null) {
            throw new BizException("心得不存在");
        }
        if (!AuditStatus.PENDING.equals(journal.getAuditStatus())) {
            throw new BizException("该心得不在待审核状态");
        }
        if (approve) {
            journalMapper.updateAudit(id, AuditStatus.APPROVED, null);
        } else {
            if (reason == null || reason.isBlank()) {
                throw new BizException("驳回请填写原因");
            }
            journalMapper.updateAudit(id, AuditStatus.REJECTED, reason.trim());
        }
    }

    @Override
    @Transactional
    public void deleteAdmin(Long id) {
        reportMapper.deleteByTarget("JOURNAL", id);
        journalMapper.deleteById(id);
    }

    @Override
    public long countPending() {
        return journalMapper.countByAuditStatus(AuditStatus.PENDING);
    }
}
