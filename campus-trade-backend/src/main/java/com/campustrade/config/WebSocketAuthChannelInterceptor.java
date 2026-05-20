package com.campustrade.config;

import com.campustrade.common.ErrorCode;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.security.JwtUtils;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private static final String WS_AUTH_USER_KEY = "WS_AUTH_USER";
    private static final String WS_DEBUG_TOPIC = "/topic/ws-debug";

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectProvider<SimpMessagingTemplate> messagingTemplateProvider;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "WebSocket缺少登录令牌");
            }

            String token = authHeader.substring(7);
            if (!jwtUtils.validateToken(token)) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "WebSocket登录已失效，请重新登录");
            }

            String username = jwtUtils.getUsernameFromToken(token);
            User user = userService.getUserByUsername(username);
            if (user == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "WebSocket用户不存在");
            }

            Principal authentication = buildPrincipal(username);
            accessor.setUser(authentication);

            Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
            if (sessionAttributes != null) {
                sessionAttributes.put(WS_AUTH_USER_KEY, username);
            }
            return message;
        }

        restoreUserFromSession(accessor);

        String username = resolveUsername(accessor);
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand()) && username != null) {
            sendDebug(username, accessor, "SUBSCRIBE_RECEIVED", "服务端已收到订阅帧");
        }

        if (StompCommand.SEND.equals(accessor.getCommand())) {
            if (accessor.getUser() == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "WebSocket未认证，无法发送消息");
            }
            if (username != null) {
                sendDebug(username, accessor, "SEND_RECEIVED", "服务端拦截器已收到发送帧");
            }
        }

        return message;
    }

    private void restoreUserFromSession(StompHeaderAccessor accessor) {
        if (accessor.getUser() != null) {
            return;
        }

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes == null) {
            return;
        }

        Object username = sessionAttributes.get(WS_AUTH_USER_KEY);
        if (username instanceof String value && !value.isBlank()) {
            accessor.setUser(buildPrincipal(value));
        }
    }

    private String resolveUsername(StompHeaderAccessor accessor) {
        Principal user = accessor.getUser();
        if (user != null && user.getName() != null && !user.getName().isBlank()) {
            return user.getName();
        }

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes == null) {
            return null;
        }

        Object username = sessionAttributes.get(WS_AUTH_USER_KEY);
        if (username instanceof String value && !value.isBlank()) {
            return value;
        }
        return null;
    }

    private void sendDebug(String username, StompHeaderAccessor accessor, String event, String detail) {
        SimpMessagingTemplate messagingTemplate = messagingTemplateProvider.getIfAvailable();
        if (messagingTemplate == null) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", event);
        payload.put("detail", detail);
        payload.put("command", accessor.getCommand() != null ? accessor.getCommand().name() : null);
        payload.put("destination", accessor.getDestination());
        payload.put("sessionId", accessor.getSessionId());
        payload.put("user", username);
        messagingTemplate.convertAndSendToUser(username, "/queue/ws-debug", payload);
        messagingTemplate.convertAndSend(WS_DEBUG_TOPIC, payload);
    }

    private Principal buildPrincipal(String username) {
        return new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
    }
}
