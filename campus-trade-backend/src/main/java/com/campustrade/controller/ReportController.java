package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.ReportAppealDTO;
import com.campustrade.dto.ReportCreateDTO;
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

@Tag(name = "投诉举报接口")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 用户发起订单投诉。
     * @param dto 投诉提交参数
     * @param userDetails Spring Security 当前认证主体
     * @return 新建投诉记录
     */
    @Operation(summary = "用户发起订单投诉")
    @PostMapping
    public Result<Report> createReport(@Valid @RequestBody ReportCreateDTO dto,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Report report = reportService.createOrderReport(user.getId(), dto);
        return Result.success("投诉提交成功", report);
    }

    /**
     * 用户发起二次投诉（申诉）。
     * @param reportId 父投诉 ID
     * @param dto 二次投诉参数
     * @param userDetails Spring Security 当前认证主体
     * @return 新建二次投诉记录
     */
    @Operation(summary = "用户发起二次投诉")
    @PostMapping("/{reportId}/appeal")
    public Result<Report> createAppeal(@PathVariable Long reportId,
                                       @Valid @RequestBody ReportAppealDTO dto,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Report report = reportService.createAppealReport(user.getId(), reportId, dto);
        return Result.success("二次投诉提交成功", report);
    }

    /**
     * 获取当前用户投诉记录。
     * @param page 页码
     * @param size 每页数量
     * @param orderId 订单 ID（可选筛选）
     * @param userDetails Spring Security 当前认证主体
     * @return 投诉分页结果
     */
    @Operation(summary = "获取我的投诉记录")
    @GetMapping("/my")
    public Result<Page<Report>> getMyReports(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "20") Integer size,
                                             @RequestParam(required = false) Long orderId,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<Report> reports = reportService.getMyReports(user.getId(), page, size, orderId);
        return Result.success(reports);
    }
}
