package com.campustrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campustrade.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Update("""
            UPDATE `message`
            SET read_status = 1
            WHERE room_id = #{roomId}
              AND sender_id <> #{userId}
              AND read_status = 0
            """)
    int markRoomMessagesAsRead(@Param("roomId") Long roomId, @Param("userId") Long userId);
}
