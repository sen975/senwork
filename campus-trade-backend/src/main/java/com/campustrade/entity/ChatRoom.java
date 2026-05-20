package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_room")
public class ChatRoom extends BaseEntity {

    // 关联商品 ID
    private Long productId;
    // 关联求购单 ID
    private Long requestId;
    // 会话用户1 ID
    private Long user1Id;
    // 会话用户2 ID
    private Long user2Id;
    // 最后一条消息内容
    private String lastMessage;
    // 最后一条消息时间
    private LocalDateTime lastMessageTime;

    // 会话用户1信息（非数据库字段）
    @TableField(exist = false)
    private User user1;

    // 会话用户2信息（非数据库字段）
    @TableField(exist = false)
    private User user2;

    // 当前用户未读数（非数据库字段）
    @TableField(exist = false)
    private Integer unreadCount;
}
