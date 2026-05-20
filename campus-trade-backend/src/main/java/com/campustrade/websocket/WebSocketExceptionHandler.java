package com.campustrade.websocket;

import com.campustrade.exception.BusinessException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class WebSocketExceptionHandler {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketExceptionHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageExceptionHandler(BusinessException.class)
    public void handleBusinessException(BusinessException exception, Principal principal) {
        sendError(principal, exception.getCode(), exception.getMessage());
    }

    @MessageExceptionHandler(Exception.class)
    public void handleException(Exception exception, Principal principal) {
        sendError(principal, 500, exception.getMessage() != null ? exception.getMessage() : "WebSocket内部错误");
    }

    private void sendError(Principal principal, Integer code, String message) {
        if (principal == null) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("code", code);
        payload.put("message", message);
        messagingTemplate.convertAndSendToUser(principal.getName(), "/queue/errors", payload);
    }
}
