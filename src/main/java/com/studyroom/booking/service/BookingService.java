package com.studyroom.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studyroom.booking.dto.BookingRequest;
import com.studyroom.booking.dto.BookingVO;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    /** 创建预约 */
    BookingVO createBooking(Long userId, BookingRequest request);

    /** 签到 */
    void checkIn(Long bookingId, Long userId);

    /** 取消预约 */
    void cancelBooking(Long bookingId, Long userId);

    /** 我的预约列表 */
    IPage<BookingVO> getMyBookings(Long userId, int page, int size, String status);

    /** 自习室日历查询 */
    List<BookingVO> getCalendar(Long roomId, LocalDate date);

    /** 管理员查询所有预约 */
    IPage<BookingVO> getAllBookings(int page, int size, Long roomId, String status, LocalDate bookingDate);
}
