package com.campustrade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campustrade.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_request")
public class PurchaseRequest extends BaseEntity {

    // 发布用户 ID
    private Long userId;
    // 求购标题
    private String title;
    // 求购描述
    private String description;
    // 最低预算
    private BigDecimal budgetMin;
    // 最高预算
    private BigDecimal budgetMax;
    // 求购分类
    private String category;
    // 求购图片
    private String images;
    // 交易地点
    private String tradeLocation;
    // 纬度
    private BigDecimal latitude;
    // 经度
    private BigDecimal longitude;
    // 浏览次数
    private Integer viewCount;
    // 求购状态
    private String status;

    // 发布用户信息
    @TableField(exist = false)
    private User user;
}
