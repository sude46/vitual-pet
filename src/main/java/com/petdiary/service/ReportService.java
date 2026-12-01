package com.petdiary.service;

import com.petdiary.entity.Report;
import com.petdiary.util.PageResult;

public interface ReportService {

    void submit(Long reporterId, String targetType, Long targetId, String reason);

    PageResult<Report> page(String status, int page, int size);

    void handle(Long id, String adminNote);

    long countPending();
}
