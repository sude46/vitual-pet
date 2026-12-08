package com.petdiary.mapper;

import com.petdiary.entity.Report;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReportMapper {

    int insert(Report report);

    Report findById(Long id);

    List<Report> findPage(@Param("status") String status,
                          @Param("offset") int offset,
                          @Param("limit") int limit);

    long countByStatus(String status);

    int handle(@Param("id") Long id, @Param("adminNote") String adminNote);

    int deleteByReporter(Long reporterId);

    int deleteByUserTargets(Long userId);

    int deleteByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    int deleteByPetTargets(Long petId);
}
