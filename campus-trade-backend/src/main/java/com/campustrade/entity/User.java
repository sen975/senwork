package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    // 用户登录名
    private String username;
    // 登录密码（加密存储）
    private String password;
    // 用户昵称
    private String nickname;
    // 头像地址
    private String avatar;
    // 手机号
    private String phone;
    // 邮箱
    private String email;
    // 学号
    private String studentId;
    // 学校名称
    private String school;
    // 校区
    private String campus;
    // 宿舍信息
    private String dormitory;
    // 学生认证状态
    private Integer verified;
    // 信用分
    private Integer creditScore;
    // 用户角色（如 USER/ADMIN）
    private String role;
    // 账号状态
    private Integer status;

    // 当前会话令牌（非数据库字段）
    @TableField(exist = false)
    private String token;
}
