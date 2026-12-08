package com.petdiary.service.impl;

import com.petdiary.entity.Report;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.ReportMapper;
import com.petdiary.service.ReportService;
import com.petdiary.util.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;

    public ReportServiceImpl(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @Override
    public void submit(Long reporterId, String targetType, Long targetId, String reason) {
        if (!"JOURNAL".equals(targetType) && !"PET".equals(targetType)) {
            throw new BizException("举报对象类型不合法");
        }
        if (targetId == null) {
            throw new BizException("举报对象不能为空");
        }
        if (reason == null || reason.isBlank()) {
            throw new BizException("请填写举报理由");
        }
        if (reason.trim().length() > 200) {
            throw new BizException("举报理由不能超过 200 个字符");
        }
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReason(reason.trim());
        reportMapper.insert(report);
    }

    @Override
    public PageResult<Report> page(String status, int page, int size) {
        String queryStatus = status == null || status.isBlank() ? null : status;
        long total = queryStatus == null
                ? reportMapper.countByStatus("PENDING") + reportMapper.countByStatus("HANDLED")
                : reportMapper.countByStatus(queryStatus);
        List<Report> list = reportMapper.findPage(queryStatus, PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public void handle(Long id, String adminNote) {
        Report report = reportMapper.findById(id);
        if (report == null) {
            throw new BizException("举报记录不存在");
        }
        reportMapper.handle(id, adminNote == null ? "" : adminNote.trim());
    }

    @Override
    public long countPending() {
        return reportMapper.countByStatus("PENDING");
    }
}
