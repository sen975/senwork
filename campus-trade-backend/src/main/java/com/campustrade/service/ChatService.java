package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.entity.ChatRoom;
import com.campustrade.entity.Message;

import java.util.List;

public interface ChatService extends IService<ChatRoom> {
    
    ChatRoom getOrCreateRoom(Long userId, Long otherUserId, Long productId, Long requestId);
    
    List<ChatRoom> getUserRooms(Long userId);
    
    Page<Message> getMessages(Long roomId, Long userId, Integer page, Integer size);
    
    void sendMessage(Long roomId, Long senderId, String content, String type);
    
    void markAsRead(Long roomId, Long userId);

    void deleteRoom(Long roomId, Long userId);
    
    Integer getUnreadCount(Long userId);
}
