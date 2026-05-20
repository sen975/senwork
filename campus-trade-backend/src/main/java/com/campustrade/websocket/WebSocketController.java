package com.campustrade.websocket;

import com.campustrade.common.ErrorCode;
import com.campustrade.entity.Message;
import com.campustrade.exception.BusinessException;
import com.campustrade.service.ChatService;
import com.campustrade.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Controller
public class WebSocketController {

    private static final Logger log = LoggerFactory.getLogger(WebSocketController.class);
    private static final String WS_DEBUG_TOPIC = "/topic/ws-debug";

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserService userService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send/{roomId}")
    public void sendMessage(@DestinationVariable Long roomId,
                           @Payload Message message,
                           Principal principal) {
        log.info("WebSocket sendMessage invoked: roomId={}, principal={}, content={}",
                roomId,
                principal != null ? principal.getName() : null,
                message != null ? message.getContent() : null);

        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "WebSocket未认证");
        }
        com.campustrade.entity.User user = userService.getUserByUsername(principal.getName());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "用户不存在或登录已失效");
        }

        sendDebug(principal.getName(), "HANDLER_ENTERED", roomId, message, "已进入 @MessageMapping 处理器");
        chatService.sendMessage(roomId, user.getId(), message.getContent(), message.getType());
        sendDebug(principal.getName(), "MESSAGE_SAVED_AND_BROADCAST", roomId, message, "消息已落库并发送到 topic");

        Map<String, Object> ackPayload = new HashMap<>();
        ackPayload.put("roomId", roomId);
        ackPayload.put("senderId", user.getId());
        ackPayload.put("content", message.getContent());
        ackPayload.put("type", message.getType() != null ? message.getType() : "TEXT");
        ackPayload.put("status", "SERVER_ACCEPTED");
        messagingTemplate.convertAndSendToUser(principal.getName(), "/queue/chat-acks", ackPayload);
        sendDebug(principal.getName(), "ACK_SENT", roomId, message, "服务端已发送 chat-ack");
    }

    @MessageMapping("/chat.typing/{roomId}")
    public void handleTyping(@DestinationVariable Long roomId,
                            SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("typing", true);
    }

    private void sendDebug(String username, String event, Long roomId, Message message, String detail) {
        if (username == null || username.isBlank()) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", event);
        payload.put("detail", detail);
        payload.put("roomId", roomId);
        payload.put("content", message != null ? message.getContent() : null);
        payload.put("type", message != null && message.getType() != null ? message.getType() : "TEXT");
        payload.put("user", username);
        messagingTemplate.convertAndSendToUser(username, "/queue/ws-debug", payload);
        messagingTemplate.convertAndSend(WS_DEBUG_TOPIC, payload);
    }
}
