package com.campustrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campustrade.common.ErrorCode;
import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.OrderDTO;
import com.campustrade.dto.ReviewDTO;
import com.campustrade.entity.ChatRoom;
import com.campustrade.entity.Message;
import com.campustrade.entity.Order;
import com.campustrade.entity.Review;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.service.ChatService;
import com.campustrade.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "聊天接口")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    @Operation(summary = "获取或创建聊天房间")
    @PostMapping("/room")
    public Result<ChatRoom> getOrCreateRoom(@RequestParam(required = false) Long productId,
                                            @RequestParam(required = false) Long requestId,
                                            @RequestParam Long otherUserId,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        ChatRoom room = chatService.getOrCreateRoom(user.getId(), otherUserId, productId, requestId);
        return Result.success(room);
    }

    @Operation(summary = "获取我的聊天房间列表")
    @GetMapping("/rooms")
    public Result<List<ChatRoom>> getMyRooms(@AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        List<ChatRoom> rooms = chatService.getUserRooms(user.getId());
        return Result.success(rooms);
    }

    @Operation(summary = "获取聊天记录")
    @GetMapping("/room/{roomId}/messages")
    public Result<Page<Message>> getMessages(@PathVariable Long roomId,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "20") Integer size,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<Message> messages = chatService.getMessages(roomId, user.getId(), page, size);
        return Result.success(messages);
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/room/{roomId}/read")
    public Result<Void> markAsRead(@PathVariable Long roomId,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        chatService.markAsRead(roomId, user.getId());
        return Result.success(null);
    }

    @Operation(summary = "删除聊天房间")
    @DeleteMapping("/room/{roomId}")
    public Result<Void> deleteRoom(@PathVariable Long roomId,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        chatService.deleteRoom(roomId, user.getId());
        return Result.success("删除成功", null);
    }

    @Operation(summary = "发送消息（HTTP 降级）")
    @PostMapping("/room/{roomId}/message")
    public Result<Void> sendMessage(@PathVariable Long roomId,
                                    @RequestBody Message message,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        if (message == null || message.getContent() == null || message.getContent().isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "消息内容不能为空");
        }
        chatService.sendMessage(roomId, user.getId(), message.getContent().trim(), message.getType());
        return Result.success(null);
    }

    @Operation(summary = "创建订单")
    @PostMapping("/order")
    public Result<Order> createOrder(@Valid @RequestBody OrderDTO dto,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.createOrder(user.getId(), dto);
        return Result.success("创建成功", order);
    }

    @Operation(summary = "订单付款")
    @PutMapping("/order/{orderId}/pay")
    public Result<Order> payOrder(@PathVariable Long orderId,
                                  @RequestParam BigDecimal amount,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.payOrder(orderId, user.getId(), amount);
        return Result.success("付款成功", order);
    }

    @Operation(summary = "申请退款")
    @PutMapping("/order/{orderId}/refund/apply")
    public Result<Order> applyRefund(@PathVariable Long orderId,
                                     @RequestParam BigDecimal amount,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.applyRefund(orderId, user.getId(), amount);
        return Result.success("退款申请已提交", order);
    }

    @Operation(summary = "同意退款")
    @PutMapping("/order/{orderId}/refund/approve")
    public Result<Order> approveRefund(@PathVariable Long orderId,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.approveRefund(orderId, user.getId());
        return Result.success("退款已同意", order);
    }

    @Operation(summary = "拒绝退款")
    @PutMapping("/order/{orderId}/refund/reject")
    public Result<Order> rejectRefund(@PathVariable Long orderId,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.rejectRefund(orderId, user.getId());
        return Result.success("已拒绝退款", order);
    }

    @Operation(summary = "提交订单评价")
    @PostMapping("/order/{orderId}/review")
    public Result<Review> submitReview(@PathVariable Long orderId,
                                       @Valid @RequestBody ReviewDTO dto,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Review review = orderService.submitReview(orderId, user.getId(), dto);
        return Result.success("评价成功", review);
    }

    @Operation(summary = "确认交易")
    @PutMapping("/order/{orderId}/confirm")
    public Result<Order> confirmOrder(@PathVariable Long orderId,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Order order = orderService.confirmOrder(orderId, user.getId());
        return Result.success("确认成功", order);
    }

    @Operation(summary = "取消订单")
    @PutMapping("/order/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        orderService.cancelOrder(orderId, user.getId());
        return Result.success("取消成功", null);
    }

    @Operation(summary = "获取我的订单")
    @GetMapping("/orders")
    public Result<Page<Order>> getMyOrders(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) String status,
                                           @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        Page<Order> orders = orderService.getUserOrders(user.getId(), page, size, status);
        return Result.success(orders);
    }
}
