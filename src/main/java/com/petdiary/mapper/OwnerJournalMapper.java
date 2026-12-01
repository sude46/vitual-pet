package com.petdiary.mapper;

import com.petdiary.entity.OwnerJournal;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OwnerJournalMapper {

    List<OwnerJournal> findByUser(@Param("userId") Long userId,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    long countByUser(Long userId);

    List<OwnerJournal> findByUserAndPet(@Param("userId") Long userId, @Param("petId") Long petId);

    OwnerJournal findById(Long id);

    int insert(OwnerJournal journal);

    int update(OwnerJournal journal);

    int deleteById(Long id);

    List<OwnerJournal> findApprovedPublic(@Param("offset") int offset, @Param("limit") int limit);

    long countApprovedPublic();

    List<OwnerJournal> findForAudit(@Param("status") String status,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    long countByAuditStatus(String status);

    int updateAudit(@Param("id") Long id,
                    @Param("auditStatus") String auditStatus,
                    @Param("rejectReason") String rejectReason);

    int deleteByPet(Long petId);
}
