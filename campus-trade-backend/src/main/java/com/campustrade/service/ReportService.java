package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.dto.ReportAppealDTO;
import com.campustrade.dto.ReportCreateDTO;
import com.campustrade.dto.ReportHandleDTO;
import com.campustrade.entity.Report;

public interface ReportService extends IService<Report> {

    Report createOrderReport(Long reporterId, ReportCreateDTO dto);

    Report createAppealReport(Long reporterId, Long parentReportId, ReportAppealDTO dto);

    Page<Report> getMyReports(Long reporterId, Integer page, Integer size, Long orderId);

    Page<Report> getAdminReports(Integer page, Integer size, String status);

    Report getReportDetail(Long reportId);

    Report aiReviewReport(Long reportId);

    Report handleReport(Long reportId, Long handlerId, ReportHandleDTO dto);
}
