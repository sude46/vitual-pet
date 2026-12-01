package com.petdiary.service;

import com.petdiary.entity.OwnerJournal;
import com.petdiary.util.PageResult;

public interface JournalService {

    PageResult<OwnerJournal> mine(Long userId, int page, int size);

    java.util.List<OwnerJournal> mineByPet(Long userId, Long petId);

    OwnerJournal getOwned(Long id, Long userId);

    void create(Long userId, Long petId, String title, String content, Integer isPublic);

    void update(Long id, Long userId, String title, String content, Integer isPublic);

    void delete(Long id, Long userId);

    PageResult<OwnerJournal> square(int page, int size);

    PageResult<OwnerJournal> auditPage(String status, int page, int size);

    void audit(Long id, boolean approve, String reason);

    void deleteAdmin(Long id);

    long countPending();
}
