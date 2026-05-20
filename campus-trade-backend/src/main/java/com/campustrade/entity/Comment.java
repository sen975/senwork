package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("comment")
public class Comment extends BaseEntity {

    // 评论用户 ID
    private Long userId;
    // 关联商品 ID
    private Long productId;
    // 关联求购单 ID
    private Long requestId;
    // 评论内容
    private String content;
    // 父评论 ID（回复场景）
    private Long parentId;

    // 评论用户信息
    @TableField(exist = false)
    private User user;

    // 父评论对象
    @TableField(exist = false)
    private Comment parent;
}
