package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.ReportHandleDTO;
import com.campustrade.entity.Report;
import com.campustrade.entity.User;
import com.campustrade.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员-投诉处理")
@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 管理员分页查看投诉记录。
     * @param page 页码
     * @param size 每页数量
     * @param status 投诉状态筛选
     * @return 投诉分页结果
     */
    @Operation(summary = "管理员分页查看投诉")
    @GetMapping
    public Result<Page<Report>> getReports(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) String status) {
        return Result.success(reportService.getAdminReports(page, size, status));
    }

    @Operation(summary = "管理员处理投诉")
    @PutMapping("/{reportId}/ai-review")
    public Result<Report> aiReviewReport(@PathVariable Long reportId) {
        Report report = reportService.aiReviewReport(reportId);
        return Result.success("AI核对完成", report);
    }

    /**
     * 管理员处理投诉。
     * @param reportId 投诉 ID
     * @param dto 处理参数
     * @param userDetails Spring Security 当前认证主体
     * @return 处理后的投诉记录
     */
    @Operation(summary = "管理员处理投诉")
    @PutMapping("/{reportId}/handle")
    public Result<Report> handleReport(@PathVariable Long reportId,
                                       @Valid @RequestBody ReportHandleDTO dto,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User handler = currentUserResolver.requireUser(userDetails);
        Report report = reportService.handleReport(reportId, handler.getId(), dto);
        return Result.success("处理成功", report);
    }
}
