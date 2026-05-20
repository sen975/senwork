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
@TableName("orders")
public class Order extends BaseEntity {

    // 订单编号
    private String orderNo;
    // 买家用户 ID
    private Long buyerId;
    // 卖家用户 ID
    private Long sellerId;
    // 关联商品 ID
    private Long productId;
    // 关联求购单 ID
    private Long requestId;
    // 商品标题快照
    private String productTitle;
    // 成交价格
    private BigDecimal price;
    // 交易地点
    private String tradeLocation;
    // 交易时间
    private LocalDateTime tradeTime;
    // 订单来源路径（商品单/求购单等）
    private String sourcePath;
    // 订单状态
    private String status;
    // 买家是否确认
    private Integer buyerConfirmed;
    // 卖家是否确认
    private Integer sellerConfirmed;
    // 支付状态
    private String paymentStatus;
    // 退款状态
    private String refundStatus;
    // 已支付金额
    private BigDecimal paidAmount;
    // 支付时间
    private LocalDateTime paidTime;
    // 退款金额
    private BigDecimal refundAmount;
    // 退款时间
    private LocalDateTime refundTime;
    // 拒绝操作人 ID
    private Long rejectedBy;
    // 拒绝时间
    private LocalDateTime rejectedAt;

    // 买家信息（非数据库字段）
    @TableField(exist = false)
    private User buyer;

    // 卖家信息（非数据库字段）
    @TableField(exist = false)
    private User seller;

    // 商品信息（非数据库字段）
    @TableField(exist = false)
    private Product product;

    // 评价信息（非数据库字段）
    @TableField(exist = false)
    private Review review;
}
