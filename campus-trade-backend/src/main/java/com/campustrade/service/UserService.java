package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.dto.LoginDTO;
import com.campustrade.dto.RegisterDTO;
import com.campustrade.entity.User;
import com.campustrade.vo.PublicUserProfileVO;

public interface UserService extends IService<User> {

    /**
     * 用户注册。
     * @param dto 注册参数
     * @return 新建用户
     */
    User register(RegisterDTO dto);

    /**
     * 用户登录。
     * @param dto 登录参数
     * @return 登录用户（含令牌信息）
     */
    User login(LoginDTO dto);

    /**
     * 根据用户名查询用户。
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 根据用户 ID 查询用户。
     * @param id 用户 ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 获取用户公开资料。
     * @param id 用户 ID
     * @return 公开资料
     */
    PublicUserProfileVO getPublicUserProfile(Long id);

    /**
     * 更新用户个人资料。
     * @param userId 当前用户 ID
     * @param user 资料更新参数
     * @return 更新后的用户
     */
    User updateProfile(Long userId, User user);

    /**
     * 提交学生认证资料。
     * @param userId 用户 ID
     * @param studentId 学号
     * @param school 学校名称
     * @return 更新后的用户
     */
    User submitStudentVerification(Long userId, String studentId, String school);

    /**
     * 更新用户信用分。
     * @param userId 用户 ID
     * @param score 信用分
     */
    void updateCreditScore(Long userId, Integer score);

    /**
     * 管理端分页查询用户。
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param role 角色筛选
     * @param status 状态筛选
     * @param verified 认证状态筛选
     * @param school 学校筛选
     * @return 用户分页结果
     */
    Page<User> getAdminUsers(Integer page, Integer size, String keyword, String role, Integer status, Integer verified, String school);

    /**
     * 管理端分页查询认证资料。
     * @param page 页码
     * @param size 每页数量
     * @param verified 认证状态筛选
     * @param keyword 关键词
     * @return 用户分页结果
     */
    Page<User> getAdminVerificationUsers(Integer page, Integer size, Integer verified, String keyword);

    /**
     * 管理端获取用户详情。
     * @param userId 用户 ID
     * @return 用户详情
     */
    User adminGetUserDetail(Long userId);

    /**
     * 管理端更新用户状态。
     * @param userId 用户 ID
     * @param status 新状态
     * @return 更新后的用户
     */
    User adminUpdateUserStatus(Long userId, Integer status);

    /**
     * 管理端重置用户密码。
     * @param userId 用户 ID
     * @param newPassword 新密码
     * @return 更新后的用户
     */
    User adminResetPassword(Long userId, String newPassword);

    /**
     * 管理端更新认证状态。
     * @param userId 用户 ID
     * @param verified 认证状态
     * @return 更新后的用户
     */
    User adminUpdateVerification(Long userId, Integer verified);
}
