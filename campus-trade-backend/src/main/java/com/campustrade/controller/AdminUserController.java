package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.Result;
import com.campustrade.dto.AdminResetPasswordDTO;
import com.campustrade.entity.User;
import com.campustrade.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员-用户管理")
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    /**
     * 管理员分页查询用户。
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param role 角色筛选
     * @param status 账号状态筛选
     * @param verified 认证状态筛选
     * @param school 学校筛选
     * @return 用户分页结果
     */
    @Operation(summary = "管理员分页查询用户")
    @GetMapping
    public Result<Page<User>> getUsers(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String role,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(required = false) Integer verified,
                                       @RequestParam(required = false) String school) {
        Page<User> users = userService.getAdminUsers(page, size, keyword, role, status, verified, school);
        return Result.success(users);
    }

    /**
     * 管理员获取用户详情。
     * @param userId 用户 ID
     * @return 用户详情
     */
    @Operation(summary = "管理员获取用户详情")
    @GetMapping("/{userId}")
    public Result<User> getUserDetail(@PathVariable Long userId) {
        return Result.success(userService.adminGetUserDetail(userId));
    }

    @Operation(summary = "管理员更新用户状态")
    @PutMapping("/{userId}/status")
    public Result<User> updateUserStatus(@PathVariable Long userId,
                                         @RequestParam Integer status) {
        User user = userService.adminUpdateUserStatus(userId, status);
        return Result.success("更新成功", user);
    }

    @Operation(summary = "管理员重置用户密码")
    @PutMapping("/{userId}/password-reset")
    public Result<User> resetPassword(@PathVariable Long userId,
                                      @Valid @RequestBody AdminResetPasswordDTO dto) {
        User user = userService.adminResetPassword(userId, dto.getNewPassword());
        return Result.success("重置成功", user);
    }

    @Operation(summary = "管理员分页查看认证资料")
    @GetMapping("/verifications")
    public Result<Page<User>> getVerifications(@RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer size,
                                               @RequestParam(required = false) Integer verified,
                                               @RequestParam(required = false) String keyword) {
        Page<User> users = userService.getAdminVerificationUsers(page, size, verified, keyword);
        return Result.success(users);
    }

    @Operation(summary = "管理员更新认证状态")
    @PutMapping("/{userId}/verification")
    public Result<User> updateVerification(@PathVariable Long userId,
                                           @RequestParam Integer verified) {
        User user = userService.adminUpdateVerification(userId, verified);
        return Result.success("更新成功", user);
    }
}
