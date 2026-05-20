package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("report")
public class Report extends BaseEntity {

    // 举报人用户 ID
    private Long reporterId;
    // 被举报用户 ID
    private Long reportedUserId;
    // 被举报商品 ID
    private Long reportedProductId;
    // 被举报求购单 ID
    private Long reportedRequestId;
    // 关联订单 ID
    private Long orderId;
    // 举报原因类型
    private String reason;
    // 举报详情说明
    private String description;
    // 举报处理状态
    private String status;
    // 处理人用户 ID
    private Long handlerId;
    // 处理结果
    private String handleResult;
    // 申诉层级
    private Integer appealLevel;
    // 父级举报 ID
    private Long parentReportId;
    // 决策来源（人工/AI）
    private String decisionSource;
    // AI 决策理由
    private String aiDecisionReason;
    // 是否已最终定案
    private Boolean finalized;

    // 举报人信息（非数据库字段）
    @TableField(exist = false)
    private User reporter;

    // 被举报用户信息（非数据库字段）
    @TableField(exist = false)
    private User reportedUser;

    // 处理人信息（非数据库字段）
    @TableField(exist = false)
    private User handler;

    // 关联订单信息（非数据库字段）
    @TableField(exist = false)
    private Order relatedOrder;

    // 当前举报是否可申诉（非数据库字段）
    @TableField(exist = false)
    private Boolean canAppeal;

    // 父级举报对象（非数据库字段）
    @TableField(exist = false)
    private Report parentReport;
}
