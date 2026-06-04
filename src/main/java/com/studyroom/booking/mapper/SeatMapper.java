package com.studyroom.booking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studyroom.booking.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SeatMapper extends BaseMapper<Seat> {

    /** 统计指定自习室的可用座位数（非维护） */
    @Select("SELECT COUNT(*) FROM seat WHERE room_id = #{roomId} AND status = 1")
    int countAvailableByRoomId(@Param("roomId") Long roomId);
}
