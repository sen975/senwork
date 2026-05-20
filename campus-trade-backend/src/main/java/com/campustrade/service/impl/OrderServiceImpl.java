package com.campustrade.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.dto.OrderDTO;
import com.campustrade.dto.ReviewDTO;
import com.campustrade.entity.Order;
import com.campustrade.entity.Product;
import com.campustrade.entity.PurchaseRequest;
import com.campustrade.entity.Review;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.OrderMapper;
import com.campustrade.service.OrderService;
import com.campustrade.service.ProductService;
import com.campustrade.service.PurchaseRequestService;
import com.campustrade.service.ReviewService;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private ProductService productService;

    @Autowired
    private PurchaseRequestService purchaseRequestService;

    @Autowired
    private UserService userService;

    @Autowired
    private ReviewService reviewService;

    @Override
    public Order createOrder(Long buyerId, OrderDTO dto) {
        if (dto.getProductId() == null && dto.getRequestId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "商品ID和求购ID不能同时为空");
        }

        Product product = null;
        PurchaseRequest request = null;
        Long sellerId = null;
        String productTitle = null;

        if (dto.getProductId() != null) {
            product = productService.getById(dto.getProductId());
            if (product == null) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }
            if (!"ON_SALE".equals(product.getStatus())) {
                throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
            }
            sellerId = product.getUserId();
            productTitle = product.getTitle();
        } else {
            request = purchaseRequestService.getById(dto.getRequestId());
            if (request == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "求购不存在");
            }
            if (!"ACTIVE".equals(request.getStatus())) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "该求购已关闭");
            }
            sellerId = buyerId;
            buyerId = request.getUserId();
            productTitle = request.getTitle();
        }

        if (sellerId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "无法确定订单卖家");
        }
        if (buyerId.equals(sellerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "不能给自己创建订单");
        }

        BigDecimal orderPrice = dto.getPrice();
        if (orderPrice == null && product != null) {
            orderPrice = product.getPrice();
        }
        if (orderPrice == null || orderPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "订单价格必须大于0");
        }

        Order order = new Order();
        order.setOrderNo("CT" + IdUtil.getSnowflakeNextIdStr());
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setProductId(dto.getProductId());
        order.setRequestId(dto.getRequestId());
        order.setProductTitle(productTitle);
        order.setPrice(orderPrice);
        order.setTradeLocation(dto.getTradeLocation());
        order.setTradeTime(dto.getTradeTime());
        order.setSourcePath(normalizeSourcePath(dto.getSourcePath()));
        order.setStatus("PENDING");
        order.setBuyerConfirmed(0);
        order.setSellerConfirmed(0);
        order.setPaymentStatus("UNPAID");
        order.setRefundStatus("NONE");

        this.save(order);

        if (product != null) {
            product.setStatus("SOLD");
            productService.updateById(product);
            order.setProduct(product);
        }

        if (request != null) {
            request.setStatus("CLOSED");
            purchaseRequestService.updateById(request);
        }

        fillOrderDetails(order);
        return order;
    }

    @Override
    public Order confirmOrder(Long orderId, Long userId) {
        Order order = requireOrder(orderId);
        ensureParticipant(order, userId);

        if (!"PAID".equals(order.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "订单付款后才能确认交易");
        }
        if ("APPROVED".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "已退款订单无法确认交易");
        }
        if ("APPLYING".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "退款申请处理中，暂不能确认交易");
        }
        if ("CANCELLED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "已取消订单无法确认交易");
        }

        if (order.getBuyerId().equals(userId)) {
            order.setBuyerConfirmed(1);
        } else {
            order.setSellerConfirmed(1);
        }

        if (order.getBuyerConfirmed() == 1 && order.getSellerConfirmed() == 1) {
            order.setStatus("COMPLETED");
        } else {
            order.setStatus("CONFIRMED");
        }

        this.updateById(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    public void cancelOrder(Long orderId, Long userId) {
        Order order = requireOrder(orderId);
        ensureParticipant(order, userId);

        if ("COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "已完成的订单无法拒绝");
        }
        if ("CANCELLED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "订单已拒绝");
        }
        if ("PAID".equals(order.getPaymentStatus()) && !"APPROVED".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "已付款订单请先完成退款后再拒绝");
        }
        if ("APPLYING".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "退款申请处理中，暂不能拒绝订单");
        }

        order.setStatus("CANCELLED");
        order.setRejectedBy(userId);
        order.setRejectedAt(LocalDateTime.now());
        this.updateById(order);
        restoreTradeTarget(order);
    }

    @Override
    public Order payOrder(Long orderId, Long userId, BigDecimal amount) {
        Order order = requireOrder(orderId);
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只有买家可以付款");
        }
        if (!"PENDING".equals(order.getStatus()) && !"CONFIRMED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "当前订单状态不支持付款");
        }
        if (!"UNPAID".equals(order.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "订单已付款");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "付款金额必须大于0");
        }

        order.setPaymentStatus("PAID");
        order.setPaidAmount(amount);
        order.setPaidTime(LocalDateTime.now());
        order.setRefundStatus("NONE");
        this.updateById(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    public Order applyRefund(Long orderId, Long userId, BigDecimal amount) {
        Order order = requireOrder(orderId);
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只有买家可以申请退款");
        }
        if (!"PAID".equals(order.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "未付款订单无法申请退款");
        }
        if ("COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "已完成订单无法申请退款");
        }
        if (!"NONE".equals(order.getRefundStatus()) && !"REJECTED".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "当前订单已有退款流程");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "退款金额必须大于0");
        }
        if (order.getPaidAmount() != null && amount.compareTo(order.getPaidAmount()) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "退款金额不能超过付款金额");
        }

        order.setRefundStatus("APPLYING");
        order.setRefundAmount(amount);
        order.setRefundTime(null);
        this.updateById(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    public Order approveRefund(Long orderId, Long userId) {
        Order order = requireOrder(orderId);
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只有卖家可以同意退款");
        }
        if (!"APPLYING".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "当前订单没有待处理退款申请");
        }

        order.setRefundStatus("APPROVED");
        order.setPaymentStatus("REFUNDED");
        order.setRefundTime(LocalDateTime.now());
        order.setStatus("CANCELLED");
        order.setBuyerConfirmed(0);
        order.setSellerConfirmed(0);
        this.updateById(order);
        restoreTradeTarget(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    public Order rejectRefund(Long orderId, Long userId) {
        Order order = requireOrder(orderId);
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只有卖家可以拒绝退款");
        }
        if (!"APPLYING".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "当前订单没有待处理退款申请");
        }

        order.setRefundStatus("REJECTED");
        order.setRefundTime(null);
        this.updateById(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    public Order forceRefund(Long orderId, Long adminUserId) {
        Order order = requireOrder(orderId);

        if (!"PAID".equals(order.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "????????????");
        }
        if ("REFUNDED".equals(order.getPaymentStatus()) || "APPROVED".equals(order.getRefundStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "?????????");
        }

        order.setRefundStatus("APPROVED");
        order.setPaymentStatus("REFUNDED");
        order.setRefundAmount(order.getPaidAmount() != null ? order.getPaidAmount() : order.getPrice());
        order.setRefundTime(LocalDateTime.now());
        order.setStatus("REFUNDED");
        order.setBuyerConfirmed(0);
        order.setSellerConfirmed(0);
        order.setRejectedBy(adminUserId);
        order.setRejectedAt(LocalDateTime.now());
        this.updateById(order);
        restoreTradeTarget(order);
        fillOrderDetails(order);
        return order;
    }

    @Override
    @Transactional
    public Review submitReview(Long orderId, Long userId, ReviewDTO dto) {
        if (dto == null || dto.getOrderId() == null || !orderId.equals(dto.getOrderId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "评价订单信息不一致");
        }

        Order order = requireOrder(orderId);
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只有买家可以评价订单");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "只有已完成订单才能评价");
        }

        Review existingReview = reviewService.getByOrderId(orderId);
        if (existingReview != null) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR.getCode(), "该订单已评价");
        }

        Review review = new Review();
        review.setOrderId(orderId);
        review.setReviewerId(userId);
        review.setRevieweeId(order.getSellerId());
        review.setRating(dto.getRating());
        review.setContent(normalizeText(dto.getContent()));
        review.setTags(normalizeText(dto.getTags()));
        reviewService.save(review);

        int creditDelta = calculateCreditDelta(dto.getRating());
        if (creditDelta != 0) {
            userService.updateCreditScore(order.getSellerId(), creditDelta);
        }

        reviewService.fillReviewDetails(review);
        return review;
    }

    @Override
    public Page<Order> getUserOrders(Long userId, Integer page, Integer size, String status) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillOrderDetails);
        return result;
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        return this.getOne(wrapper);
    }

    private Order requireOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private void ensureParticipant(Order order, Long userId) {
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权操作此订单");
        }
    }

    private void fillOrderDetails(Order order) {
        if (order == null) {
            return;
        }
        User buyer = userService.getUserById(order.getBuyerId());
        User seller = userService.getUserById(order.getSellerId());
        order.setBuyer(buyer);
        order.setSeller(seller);

        if (order.getProductId() != null) {
            Product product = productService.getById(order.getProductId());
            order.setProduct(product);
        }

        Review review = reviewService.getByOrderId(order.getId());
        if (review != null) {
            reviewService.fillReviewDetails(review);
        }
        order.setReview(review);
    }

    private void restoreTradeTarget(Order order) {
        if (order.getProductId() != null) {
            Product product = productService.getById(order.getProductId());
            if (product != null) {
                product.setStatus("ON_SALE");
                productService.updateById(product);
            }
        }

        if (order.getRequestId() != null) {
            PurchaseRequest request = purchaseRequestService.getById(order.getRequestId());
            if (request != null) {
                request.setStatus("ACTIVE");
                purchaseRequestService.updateById(request);
            }
        }
    }

    private int calculateCreditDelta(Integer rating) {
        if (rating == null) {
            return 0;
        }
        if (rating <= 2) {
            return -1;
        }
        if (rating >= 4) {
            return 1;
        }
        return 0;
    }

    private String normalizeText(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeSourcePath(String sourcePath) {
        String normalized = normalizeText(sourcePath);
        if (normalized == null) {
            return null;
        }
        if (!normalized.matches("^/(product|request)/\\d+$")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "订单来源路径不合法");
        }
        return normalized;
    }
}
