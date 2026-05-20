package com.campustrade.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.dto.LoginDTO;
import com.campustrade.dto.RegisterDTO;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.UserMapper;
import com.campustrade.security.JwtUtils;
import com.campustrade.service.UserService;
import com.campustrade.vo.PublicUserProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public User register(RegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : "用户" + RandomUtil.randomNumbers(8));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setVerified(0);
        user.setCreditScore(100);
        user.setRole("USER");
        user.setStatus(1);

        this.save(user);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        user.setToken(token);
        user.setPassword(null);

        return user;
    }

    @Override
    public User login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        wrapper.orderByAsc(User::getId);
        User user = this.getOne(wrapper, false);

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "账号已被禁用");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        user.setToken(token);
        user.setPassword(null);

        return user;
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        wrapper.orderByAsc(User::getId);
        return this.getOne(wrapper, false);
    }

    @Override
    public User getUserById(Long id) {
        User user = this.getById(id);
        if (user != null) {
            sanitizeUser(user);
        }
        return user;
    }

    @Override
    public PublicUserProfileVO getPublicUserProfile(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return toPublicUserProfile(user);
    }

    @Override
    public User updateProfile(Long userId, User user) {
        User existUser = this.getById(userId);
        if (existUser == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getNickname() != null) {
            existUser.setNickname(user.getNickname());
        }
        if (user.getAvatar() != null) {
            existUser.setAvatar(user.getAvatar());
        }
        if (user.getPhone() != null) {
            existUser.setPhone(user.getPhone());
        }
        if (user.getEmail() != null) {
            existUser.setEmail(user.getEmail());
        }
        if (user.getDormitory() != null) {
            existUser.setDormitory(user.getDormitory());
        }

        this.updateById(existUser);
        sanitizeUser(existUser);
        return existUser;
    }

    @Override
    public User submitStudentVerification(Long userId, String studentId, String school) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        user.setStudentId(studentId.trim());
        user.setSchool(school.trim());
        user.setVerified(0);
        this.updateById(user);

        sanitizeUser(user);
        return user;
    }

    @Override
    public void updateCreditScore(Long userId, Integer score) {
        User user = this.getById(userId);
        if (user != null) {
            int currentScore = user.getCreditScore() == null ? 100 : user.getCreditScore();
            user.setCreditScore(Math.max(0, Math.min(100, currentScore + score)));
            this.updateById(user);
        }
    }

    @Override
    public Page<User> getAdminUsers(Integer page, Integer size, String keyword, String role, Integer status, Integer verified, String school) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getStudentId, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role.trim().toUpperCase());
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (verified != null) {
            wrapper.eq(User::getVerified, verified);
        }
        if (StringUtils.hasText(school)) {
            wrapper.like(User::getSchool, school.trim());
        }

        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::sanitizeUser);
        return result;
    }

    @Override
    public Page<User> getAdminVerificationUsers(Integer page, Integer size, Integer verified, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        wrapper.isNotNull(User::getStudentId)
                .ne(User::getStudentId, "")
                .isNotNull(User::getSchool)
                .ne(User::getSchool, "");

        if (verified != null) {
            wrapper.eq(User::getVerified, verified);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getStudentId, keyword)
                    .or().like(User::getSchool, keyword));
        }

        wrapper.orderByDesc(User::getUpdateTime);

        Page<User> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::sanitizeUser);
        return result;
    }

    @Override
    public User adminGetUserDetail(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        sanitizeUser(user);
        return user;
    }

    @Override
    public User adminUpdateUserStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "用户状态只能是0或1");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        user.setStatus(status);
        this.updateById(user);
        sanitizeUser(user);
        return user;
    }

    @Override
    public User adminResetPassword(Long userId, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
        sanitizeUser(user);
        return user;
    }

    @Override
    public User adminUpdateVerification(Long userId, Integer verified) {
        if (verified == null || (verified != 0 && verified != 1)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "认证状态只能是0或1");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (!StringUtils.hasText(user.getStudentId()) || !StringUtils.hasText(user.getSchool())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "该用户尚未提交认证资料");
        }

        user.setVerified(verified);
        this.updateById(user);
        sanitizeUser(user);
        return user;
    }

    private PublicUserProfileVO toPublicUserProfile(User user) {
        PublicUserProfileVO profile = new PublicUserProfileVO();
        profile.setId(user.getId());
        profile.setNickname(user.getNickname());
        profile.setAvatar(user.getAvatar());
        profile.setSchool(user.getSchool());
        profile.setVerified(user.getVerified());
        profile.setCreditScore(user.getCreditScore());
        profile.setCreateTime(user.getCreateTime());
        return profile;
    }

    private void sanitizeUser(User user) {
        user.setPassword(null);
    }
}
