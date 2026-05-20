package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.dto.OrderDTO;
import com.campustrade.dto.ReviewDTO;
import com.campustrade.entity.Order;
import com.campustrade.entity.Review;

import java.math.BigDecimal;

public interface OrderService extends IService<Order> {

    Order createOrder(Long buyerId, OrderDTO dto);

    Order confirmOrder(Long orderId, Long userId);

    void cancelOrder(Long orderId, Long userId);

    Order payOrder(Long orderId, Long userId, BigDecimal amount);

    Order applyRefund(Long orderId, Long userId, BigDecimal amount);

    Order approveRefund(Long orderId, Long userId);

    Order rejectRefund(Long orderId, Long userId);

    Order forceRefund(Long orderId, Long adminUserId);

    Review submitReview(Long orderId, Long userId, ReviewDTO dto);

    Page<Order> getUserOrders(Long userId, Integer page, Integer size, String status);

    Order getByOrderNo(String orderNo);
}
