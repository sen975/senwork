package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.PurchaseRequestDTO;
import com.campustrade.entity.PurchaseRequest;
import com.campustrade.entity.User;
import com.campustrade.service.PurchaseRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "求购接口")
@RestController
@RequestMapping("/api/requests")
public class PurchaseRequestController {

    @Autowired
    private PurchaseRequestService purchaseRequestService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 发布求购信息。
     * @param dto 求购发布参数
     * @param userDetails Spring Security 当前认证主体
     * @return 新建求购信息
     */
    @Operation(summary = "发布求购")
    @PostMapping
    public Result<PurchaseRequest> publishRequest(@Valid @RequestBody PurchaseRequestDTO dto,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        PurchaseRequest request = purchaseRequestService.publishRequest(user.getId(), dto);
        return Result.success("发布成功", request);
    }

    /**
     * 更新求购信息。
     * @param id 求购 ID
     * @param dto 求购更新参数
     * @param userDetails Spring Security 当前认证主体
     * @return 更新后的求购信息
     */
    @Operation(summary = "更新求购")
    @PutMapping("/{id}")
    public Result<PurchaseRequest> updateRequest(@PathVariable Long id,
                                                  @Valid @RequestBody PurchaseRequestDTO dto,
                                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        PurchaseRequest request = purchaseRequestService.updateRequest(user.getId(), id, dto);
        return Result.success("更新成功", request);
    }

    /**
     * 删除求购信息。
     * @param id 求购 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 删除结果
     */
    @Operation(summary = "删除求购")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRequest(@PathVariable Long id,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        purchaseRequestService.deleteRequest(user.getId(), id);
        return Result.success("删除成功", null);
    }

    /**
     * 关闭求购信息。
     * @param id 求购 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 关闭结果
     */
    @Operation(summary = "关闭求购")
    @PutMapping("/{id}/close")
    public Result<Void> closeRequest(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        purchaseRequestService.closeRequest(user.getId(), id);
        return Result.success("关闭成功", null);
    }

    /**
     * 获取求购详情。
     * @param id 求购 ID
     * @return 求购详情
     */
    @Operation(summary = "获取求购详情")
    @GetMapping("/{id}")
    public Result<PurchaseRequest> getRequestDetail(@PathVariable Long id) {
        PurchaseRequest request = purchaseRequestService.getRequestDetail(id);
        purchaseRequestService.incrementViewCount(id);
        return Result.success(request);
    }

    /**
     * 获取求购分页列表。
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param category 分类筛选
     * @param sortBy 排序字段
     * @return 求购分页结果
     */
    @Operation(summary = "获取求购列表")
    @GetMapping
    public Result<Page<PurchaseRequest>> getRequestPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sortBy) {
        Page<PurchaseRequest> result = purchaseRequestService.getRequestPage(page, size, keyword, category, sortBy);
        return Result.success(result);
    }

    @Operation(summary = "获取我的求购列表")
    @GetMapping("/my")
    public Result<Page<PurchaseRequest>> getMyRequestPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<PurchaseRequest> result = purchaseRequestService.getMyRequestPage(user.getId(), page, size, status);
        return Result.success(result);
    }
}
