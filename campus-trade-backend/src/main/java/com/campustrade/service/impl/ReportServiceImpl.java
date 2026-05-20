package com.campustrade.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.dto.AiReportDecisionDTO;
import com.campustrade.dto.ReportAppealDTO;
import com.campustrade.dto.ReportCreateDTO;
import com.campustrade.dto.ReportHandleDTO;
import com.campustrade.entity.Order;
import com.campustrade.entity.Report;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.ReportMapper;
import com.campustrade.service.AiAssistantService;
import com.campustrade.service.OrderService;
import com.campustrade.service.ReportService;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private AiAssistantService aiAssistantService;

    @Override
    public Report createOrderReport(Long reporterId, ReportCreateDTO dto) {
        Order order = requireOrder(dto.getOrderId());
        ensureOrderParticipant(order, reporterId);
        ensureOrderReportAllowed(order, reporterId);
        ensureNoActiveReportForOrder(order.getId(), reporterId);

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setReportedUserId(resolveReportedUserId(order, reporterId));
        report.setReportedProductId(order.getProductId());
        report.setReportedRequestId(order.getRequestId());
        report.setOrderId(order.getId());
        report.setReason(dto.getReason().trim());
        report.setDescription(trimToNull(dto.getDescription()));
        report.setAppealLevel(1);
        report.setParentReportId(null);
        report.setDecisionSource("AI");
        report.setAiDecisionReason(null);
        report.setStatus("PENDING");
        report.setHandlerId(null);
        report.setHandleResult(null);
        report.setFinalized(false);
        this.save(report);

        markOrderRefundApplying(order);
        applyAiReview(report, order);
        Report saved = requireReport(report.getId());
        fillReportDetails(saved);
        return saved;
    }

    @Override
    public Report createAppealReport(Long reporterId, Long parentReportId, ReportAppealDTO dto) {
        Report parentReport = requireReport(parentReportId);
        if (!reporterId.equals(parentReport.getReporterId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权申诉该投诉记录");
        }
        if (resolveAppealLevel(parentReport) != 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "当前投诉记录不支持再次申诉");
        }
        if (!"AI".equals(resolveDecisionSource(parentReport))) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "仅 AI 首审结果支持发起二次投诉");
        }
        if (Boolean.TRUE.equals(parentReport.getFinalized())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "该投诉已进入终局处理，不能重复申诉");
        }
        if (!isTerminalStatus(parentReport.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "当前投诉尚未形成首审结论，暂不能申诉");
        }
        ensureNoAppealChild(parentReportId);

        Report appealReport = new Report();
        appealReport.setReporterId(reporterId);
        appealReport.setReportedUserId(parentReport.getReportedUserId());
        appealReport.setReportedProductId(parentReport.getReportedProductId());
        appealReport.setReportedRequestId(parentReport.getReportedRequestId());
        appealReport.setOrderId(parentReport.getOrderId());
        appealReport.setReason(dto.getReason().trim());
        appealReport.setDescription(trimToNull(dto.getDescription()));
        appealReport.setAppealLevel(2);
        appealReport.setParentReportId(parentReportId);
        appealReport.setDecisionSource("ADMIN");
        appealReport.setAiDecisionReason(null);
        appealReport.setStatus("PENDING");
        appealReport.setHandlerId(null);
        appealReport.setHandleResult(null);
        appealReport.setFinalized(false);
        this.save(appealReport);

        parentReport.setFinalized(true);
        this.updateById(parentReport);
        Order order = requireOrder(parentReport.getOrderId());
        markOrderRefundApplying(order);

        Report saved = requireReport(appealReport.getId());
        fillReportDetails(saved);
        return saved;
    }

    @Override
    public Page<Report> getMyReports(Long reporterId, Integer page, Integer size, Long orderId) {
        Page<Report> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Report::getReporterId, reporterId);

        if (orderId != null) {
            wrapper.eq(Report::getOrderId, orderId);
        }

        wrapper.orderByDesc(Report::getCreateTime);
        Page<Report> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillReportDetails);
        return result;
    }

    @Override
    public Page<Report> getAdminReports(Integer page, Integer size, String status) {
        Page<Report> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(status)) {
            wrapper.eq(Report::getStatus, status.trim().toUpperCase());
        }

        wrapper.orderByDesc(Report::getCreateTime);
        Page<Report> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillReportDetails);
        return result;
    }

    @Override
    public Report getReportDetail(Long reportId) {
        Report report = requireReport(reportId);
        fillReportDetails(report);
        return report;
    }

    @Override
    public Report aiReviewReport(Long reportId) {
        Report report = requireReport(reportId);
        ensureAiReviewable(report);
        Order order = requireOrder(report.getOrderId());
        applyAiReview(report, order);
        Report updated = requireReport(reportId);
        fillReportDetails(updated);
        return updated;
    }

    @Override
    public Report handleReport(Long reportId, Long handlerId, ReportHandleDTO dto) {
        Report report = requireReport(reportId);
        if (Boolean.TRUE.equals(report.getFinalized())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "该投诉已完成终局处理");
        }
        if (resolveAppealLevel(report) == 1 && "AI".equals(resolveDecisionSource(report)) && isTerminalStatus(report.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "AI 首审已完成，如有异议请发起二次投诉");
        }

        String status = dto.getStatus().trim().toUpperCase();
        if (!"PENDING".equals(status) && !"PROCESSING".equals(status) && !"RESOLVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "处理状态不合法");
        }

        report.setStatus(status);
        report.setHandlerId(handlerId);
        report.setHandleResult(trimToNull(dto.getHandleResult()));
        report.setDecisionSource("ADMIN");
        report.setFinalized(isTerminalStatus(status));
        this.updateById(report);

        if (dto.getCreditDelta() != null && dto.getCreditDelta() != 0 && report.getReportedUserId() != null) {
            userService.updateCreditScore(report.getReportedUserId(), dto.getCreditDelta());
        }
        if (dto.getReportedUserStatus() != null && report.getReportedUserId() != null) {
            userService.adminUpdateUserStatus(report.getReportedUserId(), dto.getReportedUserStatus());
        }
        if (Boolean.TRUE.equals(dto.getForceRefund())) {
            if (report.getOrderId() == null) {
                throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "????????????????");
            }
            orderService.forceRefund(report.getOrderId(), handlerId);
        }

        Report updated = requireReport(reportId);
        fillReportDetails(updated);
        return updated;
    }

    private void applyAiReview(Report report, Order order) {
        User reporter = report.getReporterId() == null ? null : userService.getUserById(report.getReporterId());
        User reportedUser = report.getReportedUserId() == null ? null : userService.getUserById(report.getReportedUserId());
        AiReportDecisionDTO decision = aiAssistantService.reviewOrderReport(report, order, reporter, reportedUser);

        report.setDecisionSource("AI");
        report.setAiDecisionReason(trimToNull(decision.getReason()));
        report.setHandleResult(trimToNull(defaultIfBlank(decision.getHandleResult(), decision.getSummary())));
        report.setHandlerId(null);
        report.setFinalized(false);

        if ("RESOLVED".equals(decision.getDecision())) {
            report.setStatus("RESOLVED");
            report.setFinalized(true);
            if (order != null && "PAID".equals(order.getPaymentStatus())) {
                orderService.forceRefund(order.getId(), 0L);
            }
        } else {
            report.setStatus("REJECTED");
            markOrderRefundRejected(order);
        }
        this.updateById(report);
    }

    private void fillReportDetails(Report report) {
        if (report == null) {
            return;
        }

        report.setAppealLevel(resolveAppealLevel(report));
        report.setDecisionSource(resolveDecisionSource(report));
        report.setFinalized(Boolean.TRUE.equals(report.getFinalized()));
        report.setCanAppeal(canAppeal(report));

        if (report.getReporterId() != null) {
            report.setReporter(userService.getUserById(report.getReporterId()));
        }
        if (report.getReportedUserId() != null) {
            report.setReportedUser(userService.getUserById(report.getReportedUserId()));
        }
        if (report.getHandlerId() != null) {
            report.setHandler(userService.getUserById(report.getHandlerId()));
        }
        if (report.getOrderId() != null) {
            Order order = orderService.getById(report.getOrderId());
            if (order != null) {
                order.setBuyer(userService.getUserById(order.getBuyerId()));
                order.setSeller(userService.getUserById(order.getSellerId()));
            }
            report.setRelatedOrder(order);
        }
        if (report.getParentReportId() != null) {
            Report parentReport = this.getById(report.getParentReportId());
            if (parentReport != null) {
                parentReport.setAppealLevel(resolveAppealLevel(parentReport));
                parentReport.setDecisionSource(resolveDecisionSource(parentReport));
                parentReport.setFinalized(Boolean.TRUE.equals(parentReport.getFinalized()));
                parentReport.setCanAppeal(false);
                parentReport.setReporter(parentReport.getReporterId() == null ? null : userService.getUserById(parentReport.getReporterId()));
                parentReport.setReportedUser(parentReport.getReportedUserId() == null ? null : userService.getUserById(parentReport.getReportedUserId()));
                parentReport.setHandler(parentReport.getHandlerId() == null ? null : userService.getUserById(parentReport.getHandlerId()));
            }
            report.setParentReport(parentReport);
        }
    }

    private void ensureOrderParticipant(Order order, Long reporterId) {
        boolean isBuyer = order.getBuyerId().equals(reporterId);
        boolean isSeller = order.getSellerId().equals(reporterId);
        if (!isBuyer && !isSeller) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权投诉该订单");
        }
    }


    private void ensureOrderReportAllowed(Order order, Long reporterId) {
        if (!order.getBuyerId().equals(reporterId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "?????????????????");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "???????????");
        }
        if (!"PAID".equals(order.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "??????????????");
        }
    }

    private Long resolveReportedUserId(Order order, Long reporterId) {
        return order.getBuyerId().equals(reporterId) ? order.getSellerId() : order.getBuyerId();
    }


    private void ensureNoActiveReportForOrder(Long orderId, Long reporterId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getOrderId, orderId)
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getFinalized, false);
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "?????????????????????????");
        }
    }

    private void ensureNoAppealChild(Long parentReportId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getParentReportId, parentReportId);
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "该投诉已提交过二次投诉");
        }
    }

    private boolean canAppeal(Report report) {
        return resolveAppealLevel(report) == 1
                && "AI".equals(resolveDecisionSource(report))
                && !Boolean.TRUE.equals(report.getFinalized())
                && "REJECTED".equals(report.getStatus());
    }

    private void markOrderRefundApplying(Order order) {
        if (order == null || !"PAID".equals(order.getPaymentStatus()) || "REFUNDED".equals(order.getPaymentStatus())) {
            return;
        }
        order.setRefundStatus("APPLYING");
        if (order.getRefundAmount() == null || order.getRefundAmount().compareTo(order.getPrice()) <= 0) {
            order.setRefundAmount(order.getPaidAmount() != null ? order.getPaidAmount() : order.getPrice());
        }
        order.setRefundTime(null);
        orderService.updateById(order);
    }

    private void markOrderRefundRejected(Order order) {
        if (order == null || "REFUNDED".equals(order.getPaymentStatus())) {
            return;
        }
        order.setRefundStatus("REJECTED");
        order.setRefundTime(null);
        orderService.updateById(order);
    }

    private void ensureAiReviewable(Report report) {
        if (resolveAppealLevel(report) != 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "二次投诉不支持 AI 重核");
        }
        if (Boolean.TRUE.equals(report.getFinalized())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "该投诉已完成终局处理");
        }
        if ("ADMIN".equals(resolveDecisionSource(report)) && report.getHandlerId() != null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "当前投诉已进入管理员裁决阶段，不能重新发起 AI 核对");
        }
        if (report.getOrderId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "关联订单不存在，不能进行 AI 核对");
        }
    }

    private int resolveAppealLevel(Report report) {
        return report.getAppealLevel() == null ? 1 : report.getAppealLevel();
    }

    private String resolveDecisionSource(Report report) {
        if (StrUtil.isNotBlank(report.getDecisionSource())) {
            return report.getDecisionSource().trim().toUpperCase();
        }
        return report.getHandlerId() == null ? "AI" : "ADMIN";
    }

    private boolean isTerminalStatus(String status) {
        return "RESOLVED".equals(status) || "REJECTED".equals(status);
    }

    private Order requireOrder(Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private Report requireReport(Long reportId) {
        Report report = this.getById(reportId);
        if (report == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "投诉记录不存在");
        }
        return report;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultIfBlank(String value, String fallback) {
        return StrUtil.isBlank(value) ? fallback : value.trim();
    }
}
