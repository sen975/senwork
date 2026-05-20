package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {

    // 消息主键 ID
    @TableId
    private Long id;

    // 所属会话房间 ID
    private Long roomId;
    // 发送者用户 ID
    private Long senderId;
    // 消息内容
    private String content;
    // 消息类型（文本/图片/系统等）
    private String type;
    // 已读状态
    private Integer readStatus;

    // 创建时间
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 逻辑删除标记
    @TableLogic
    private Integer deleted;

    // 发送者信息（非数据库字段）
    @TableField(exist = false)
    private User sender;
}
