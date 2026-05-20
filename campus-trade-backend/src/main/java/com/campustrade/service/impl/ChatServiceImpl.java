package com.campustrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.entity.ChatRoom;
import com.campustrade.entity.Message;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.ChatRoomMapper;
import com.campustrade.mapper.MessageMapper;
import com.campustrade.service.ChatService;
import com.campustrade.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatServiceImpl extends ServiceImpl<ChatRoomMapper, ChatRoom> implements ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public ChatRoom getOrCreateRoom(Long userId, Long otherUserId, Long productId, Long requestId) {
        LambdaQueryWrapper<ChatRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatRoom::getUser1Id, userId).eq(ChatRoom::getUser2Id, otherUserId))
               .or(w -> w.eq(ChatRoom::getUser1Id, otherUserId).eq(ChatRoom::getUser2Id, userId));

        if (productId != null) {
            wrapper.eq(ChatRoom::getProductId, productId);
        }
        if (requestId != null) {
            wrapper.eq(ChatRoom::getRequestId, requestId);
        }

        ChatRoom room = this.getOne(wrapper, false);

        if (room == null) {
            room = new ChatRoom();
            room.setUser1Id(Math.min(userId, otherUserId));
            room.setUser2Id(Math.max(userId, otherUserId));
            room.setProductId(productId);
            room.setRequestId(requestId);
            this.save(room);
        }

        fillRoomUsers(room, userId);
        return room;
    }

    @Override
    public List<ChatRoom> getUserRooms(Long userId) {
        LambdaQueryWrapper<ChatRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRoom::getUser1Id, userId)
               .or()
               .eq(ChatRoom::getUser2Id, userId)
               .orderByDesc(ChatRoom::getLastMessageTime);

        List<ChatRoom> rooms = this.list(wrapper);
        rooms.forEach(room -> fillRoomUsers(room, userId));
        return rooms;
    }

    @Override
    public Page<Message> getMessages(Long roomId, Long userId, Integer page, Integer size) {
        ChatRoom room = this.getById(roomId);
        validateRoomMember(room, userId);

        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getRoomId, roomId)
               .orderByDesc(Message::getCreateTime);

        Page<Message> result = messageMapper.selectPage(pageParam, wrapper);

        result.getRecords().forEach(message -> {
            User sender = userService.getUserById(message.getSenderId());
            message.setSender(sender);
        });

        return result;
    }

    @Override
    public void sendMessage(Long roomId, Long senderId, String content, String type) {
        ChatRoom room = this.getById(roomId);
        validateRoomMember(room, senderId);

        Message message = new Message();
        message.setRoomId(roomId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setType(type != null ? type : "TEXT");
        message.setReadStatus(0);

        messageMapper.insert(message);

        room.setLastMessage(content);
        room.setLastMessageTime(LocalDateTime.now());
        this.updateById(room);

        User sender = userService.getUserById(senderId);
        message.setSender(sender);

        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @Override
    public void markAsRead(Long roomId, Long userId) {
        ChatRoom room = this.getById(roomId);
        validateRoomMember(room, userId);

        try {
            messageMapper.markRoomMessagesAsRead(roomId, userId);
        } catch (Exception e) {
            log.error("markAsRead failed, roomId={}, userId={}", roomId, userId, e);
        }
    }

    @Override
    public void deleteRoom(Long roomId, Long userId) {
        ChatRoom room = this.getById(roomId);
        validateRoomMember(room, userId);

        LambdaQueryWrapper<Message> messageWrapper = new LambdaQueryWrapper<>();
        messageWrapper.eq(Message::getRoomId, roomId);
        messageMapper.delete(messageWrapper);

        this.removeById(roomId);
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        LambdaQueryWrapper<ChatRoom> roomWrapper = new LambdaQueryWrapper<>();
        roomWrapper.eq(ChatRoom::getUser1Id, userId)
                   .or()
                   .eq(ChatRoom::getUser2Id, userId);

        List<ChatRoom> rooms = this.list(roomWrapper);

        int totalUnread = 0;
        for (ChatRoom room : rooms) {
            totalUnread += getUnreadCountByRoom(room.getId(), userId);
        }

        return totalUnread;
    }

    private void fillRoomUsers(ChatRoom room, Long currentUserId) {
        User user1 = userService.getUserById(room.getUser1Id());
        User user2 = userService.getUserById(room.getUser2Id());
        room.setUser1(user1);
        room.setUser2(user2);
        room.setUnreadCount(getUnreadCountByRoom(room.getId(), currentUserId));
    }

    private void validateRoomMember(ChatRoom room, Long userId) {
        if (room == null) {
            throw new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND);
        }
        if (!userId.equals(room.getUser1Id()) && !userId.equals(room.getUser2Id())) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权访问该聊天室");
        }
    }

    private Integer getUnreadCountByRoom(Long roomId, Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getRoomId, roomId)
               .ne(Message::getSenderId, userId)
               .eq(Message::getReadStatus, 0);
        return Math.toIntExact(messageMapper.selectCount(wrapper));
    }
}
