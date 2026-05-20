package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Product extends BaseEntity {

    // 发布用户 ID
    private Long userId;
    // 商品标题
    private String title;
    // 商品描述
    private String description;
    // 售价
    private BigDecimal price;
    // 原价
    private BigDecimal originalPrice;
    // 商品分类
    private String category;
    // 成色等级
    private String conditionLevel;
    // 商品图片（通常为多图地址集合）
    private String images;
    // 交易地点描述
    private String tradeLocation;
    // 纬度
    private BigDecimal latitude;
    // 经度
    private BigDecimal longitude;
    // 浏览次数
    private Integer viewCount;
    // 想要人数
    private Integer wantCount;
    // 商品状态
    private String status;
    // 审核状态
    private String auditStatus;
    // 审核备注
    private String auditComment;
    // 审核人 ID
    private Long auditBy;
    // 审核时间
    private LocalDateTime auditTime;
    // 审核来源（人工/AI 等）
    private String auditSource;
    // AI 审核理由
    private String aiAuditReason;
    // 是否建议人工复核
    private Boolean manualReviewRecommended;

    // 发布用户信息（非数据库字段）
    @TableField(exist = false)
    private User user;

    // 当前登录用户是否已想要该商品（非数据库字段）
    @TableField(exist = false)
    private Boolean isWanted;

    // 审核人信息（非数据库字段）
    @TableField(exist = false)
    private User auditor;
}
