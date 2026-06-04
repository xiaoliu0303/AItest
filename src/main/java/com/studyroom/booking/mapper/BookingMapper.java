package com.studyroom.booking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.dto.BookingVO;
import com.studyroom.booking.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BookingMapper extends BaseMapper<Booking> {

    /**
     * 查询用户在指定座位、日期、时段的活跃预约数（防重复预约）
     */
    int countActiveBySeatDateSlot(@Param("seatId") Long seatId,
                                   @Param("bookingDate") LocalDate bookingDate,
                                   @Param("timeSlotId") Long timeSlotId);

    /**
     * 查询用户的预约列表（带自习室、座位、时段名称）
     */
    IPage<BookingVO> selectUserBookings(Page<BookingVO> page,
                                         @Param("userId") Long userId,
                                         @Param("status") String status);

    /**
     * 查询指定自习室在指定日期的所有预约（日历视图用）
     */
    List<BookingVO> selectCalendarByRoomDate(@Param("roomId") Long roomId,
                                              @Param("bookingDate") LocalDate bookingDate);

    /**
     * 管理员查询所有预约
     */
    IPage<BookingVO> selectAllBookings(Page<BookingVO> page,
                                        @Param("roomId") Long roomId,
                                        @Param("status") String status,
                                        @Param("bookingDate") LocalDate bookingDate);
}
