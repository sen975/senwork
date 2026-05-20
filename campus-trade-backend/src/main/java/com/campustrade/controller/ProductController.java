package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.ProductDTO;
import com.campustrade.entity.Product;
import com.campustrade.entity.User;
import com.campustrade.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 发布商品。
     * @param dto 商品发布参数
     * @param userDetails Spring Security 当前认证主体
     * @return 新建商品信息
     */
    @Operation(summary = "发布商品")
    @PostMapping
    public Result<Product> publishProduct(@Valid @RequestBody ProductDTO dto,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Product product = productService.publishProduct(user.getId(), dto);
        return Result.success("提交审核成功", product);
    }

    /**
     * 更新商品。
     * @param id 商品 ID
     * @param dto 商品更新参数
     * @param userDetails Spring Security 当前认证主体
     * @return 更新后的商品信息
     */
    @Operation(summary = "更新商品")
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id,
                                         @Valid @RequestBody ProductDTO dto,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Product product = productService.updateProduct(user.getId(), id, dto);
        return Result.success("修改成功，已重新提交审核", product);
    }

    /**
     * 删除商品。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 删除结果
     */
    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        productService.deleteProduct(user.getId(), id);
        return Result.success("删除成功", null);
    }

    /**
     * 下架商品。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 下架结果
     */
    @Operation(summary = "下架商品")
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelfProduct(@PathVariable Long id,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        productService.offShelfProduct(user.getId(), id);
        return Result.success("下架成功", null);
    }

    /**
     * 上架商品。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 上架结果
     */
    @Operation(summary = "上架商品")
    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelfProduct(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        productService.onShelfProduct(user.getId(), id);
        return Result.success("上架成功", null);
    }

    /**
     * 获取商品详情。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 商品详情
     */
    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = currentUserResolver.resolveUserId(userDetails);
        Product product = productService.getProductDetail(id, currentUserId);
        productService.incrementViewCount(id);
        return Result.success(product);
    }

    /**
     * 获取当前用户发布的商品分页列表。
     * @param page 页码
     * @param size 每页数量
     * @param status 商品状态筛选
     * @param userDetails Spring Security 当前认证主体
     * @return 商品分页结果
     */
    @Operation(summary = "获取我的商品列表")
    @GetMapping("/my")
    public Result<Page<Product>> getMyProductPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<Product> result = productService.getMyProductPage(user.getId(), page, size, status);
        return Result.success(result);
    }

    /**
     * 获取当前用户想要的商品分页列表。
     * @param page 页码
     * @param size 每页数量
     * @param userDetails Spring Security 当前认证主体
     * @return 商品分页结果
     */
    @Operation(summary = "获取我的收藏商品")
    @GetMapping("/wants")
    public Result<Page<Product>> getMyWantedProductPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<Product> result = productService.getMyWantedProductPage(user.getId(), page, size);
        return Result.success(result);
    }

    /**
     * 获取商品分页列表。
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param category 分类筛选
     * @param conditionLevel 成色筛选
     * @param sortBy 排序字段
     * @return 商品分页结果
     */
    @Operation(summary = "获取商品列表")
    @GetMapping
    public Result<Page<Product>> getProductPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String conditionLevel,
            @RequestParam(required = false) String sortBy) {
        Page<Product> result = productService.getProductPage(page, size, keyword, category, conditionLevel, sortBy);
        return Result.success(result);
    }

    /**
     * 标记想要商品。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 操作结果
     */
    @Operation(summary = "想要商品")
    @PostMapping("/{id}/want")
    public Result<Void> wantProduct(@PathVariable Long id,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        productService.wantProduct(user.getId(), id);
        return Result.success("操作成功", null);
    }

    /**
     * 取消想要商品。
     * @param id 商品 ID
     * @param userDetails Spring Security 当前认证主体
     * @return 操作结果
     */
    @Operation(summary = "取消想要")
    @DeleteMapping("/{id}/want")
    public Result<Void> unWantProduct(@PathVariable Long id,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        productService.unWantProduct(user.getId(), id);
        return Result.success("操作成功", null);
    }
}
