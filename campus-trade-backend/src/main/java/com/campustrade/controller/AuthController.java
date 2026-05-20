package com.campustrade.controller;

import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.LoginDTO;
import com.campustrade.dto.RegisterDTO;
import com.campustrade.dto.SubmitVerificationDTO;
import com.campustrade.entity.User;
import com.campustrade.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    /**
     * 用户注册。
     * @param dto 注册请求参数
     * @return 注册后的用户信息
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        return Result.success("注册成功", user);
    }

    /**
     * 用户登录。
     * @param dto 登录请求参数
     * @return 登录后的用户信息（含会话令牌）
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody LoginDTO dto) {
        User user = userService.login(dto);
        return Result.success("登录成功", user);
    }

    /**
     * 获取当前登录用户信息。
     * @param userDetails Spring Security 当前认证主体
     * @return 当前用户资料
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<User> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = currentUserResolver.resolveUser(userDetails);
        if (currentUser == null) {
            return Result.error(401, userDetails == null ? "未登录" : "登录已失效");
        }
        return Result.success(userService.getUserById(currentUser.getId()));
    }

    /**
     * 提交学生认证资料。
     * @param dto 认证资料（学号、学校等）
     * @param userDetails Spring Security 当前认证主体
     * @return 更新后的用户信息
     */
    @Operation(summary = "提交学生认证资料")
    @PostMapping("/verification")
    public Result<User> submitVerification(@Valid @RequestBody SubmitVerificationDTO dto,
                                           @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = currentUserResolver.requireUser(userDetails);
        User user = userService.submitStudentVerification(currentUser.getId(), dto.getStudentId(), dto.getSchool());
        return Result.success("认证资料已提交，请等待审核", user);
    }
}
