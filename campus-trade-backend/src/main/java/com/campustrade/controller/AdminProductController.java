package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.entity.Product;
import com.campustrade.entity.User;
import com.campustrade.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员-商品审核")
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 管理员分页查看商品审核列表。
     * @param page 页码
     * @param size 每页数量
     * @param auditStatus 审核状态筛选
     * @param keyword 关键词筛选
     * @return 商品分页结果
     */
    @Operation(summary = "管理员分页查看商品")
    @GetMapping
    public Result<Page<Product>> getProducts(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             @RequestParam(required = false) String auditStatus,
                                             @RequestParam(required = false) String keyword) {
        return Result.success(productService.getAdminProductPage(page, size, auditStatus, keyword));
    }

    /**
     * 使用 AI 对商品进行审核。
     * @param productId 商品 ID
     * @return 审核后的商品信息
     */
    @Operation(summary = "管理员通过商品审核")
    @PutMapping("/{productId}/ai-review")
    public Result<Product> aiReviewProduct(@PathVariable Long productId) {
        Product product = productService.aiReviewProduct(productId);
        return Result.success("AI审核完成", product);
    }

    /**
     * 管理员人工通过商品审核。
     * @param productId 商品 ID
     * @param auditComment 审核备注
     * @param userDetails Spring Security 当前认证主体
     * @return 审核后的商品信息
     */
    @Operation(summary = "管理员通过商品审核")
    @PutMapping("/{productId}/approve")
    public Result<Product> approveProduct(@PathVariable Long productId,
                                          @RequestParam(required = false) String auditComment,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        User admin = currentUserResolver.requireUser(userDetails);
        Product product = productService.approveProduct(admin.getId(), productId, auditComment);
        return Result.success("审核通过", product);
    }

    @Operation(summary = "管理员驳回商品审核")
    @PutMapping("/{productId}/reject")
    public Result<Product> rejectProduct(@PathVariable Long productId,
                                         @RequestParam(required = false) String auditComment,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        User admin = currentUserResolver.requireUser(userDetails);
        Product product = productService.rejectProduct(admin.getId(), productId, auditComment);
        return Result.success("已驳回", product);
    }
}
