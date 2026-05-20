package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("review")
public class Review extends BaseEntity {

    // 关联订单 ID
    private Long orderId;
    // 评价人用户 ID
    private Long reviewerId;
    // 被评价人用户 ID
    private Long revieweeId;
    // 评分
    private Integer rating;
    // 评价内容
    private String content;
    // 评价标签（通常为逗号分隔）
    private String tags;

    // 评价人信息
    @TableField(exist = false)
    private User reviewer;

    // 被评价人信息
    @TableField(exist = false)
    private User reviewee;
}
