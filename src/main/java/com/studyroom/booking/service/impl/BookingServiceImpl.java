package com.studyroom.booking.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.dto.BookingRequest;
import com.studyroom.booking.dto.BookingVO;
import com.studyroom.booking.entity.Booking;
import com.studyroom.booking.entity.Seat;
import com.studyroom.booking.entity.TimeSlot;
import com.studyroom.booking.mapper.BookingMapper;
import com.studyroom.booking.mapper.RoomMapper;
import com.studyroom.booking.mapper.SeatMapper;
import com.studyroom.booking.mapper.TimeSlotMapper;
import com.studyroom.booking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private TimeSlotMapper timeSlotMapper;

    @Override
    @Transactional
    public BookingVO createBooking(Long userId, BookingRequest request) {
        // 1. 验证座位存在且可用
        Seat seat = seatMapper.selectById(request.getSeatId());
        if (seat == null) {
            throw new BusinessException(404, "Seat not found");
        }
        if (seat.getStatus() == 0) {
            throw new BusinessException(400, "Seat is under maintenance");
        }
        if (!seat.getRoomId().equals(request.getRoomId())) {
            throw new BusinessException(400, "Seat does not belong to the specified room");
        }

        // 2. 验证自习室存在且开放
        if (roomMapper.selectById(request.getRoomId()) == null) {
            throw new BusinessException(404, "Room not found");
        }

        // 3. 验证时段存在
        TimeSlot slot = timeSlotMapper.selectById(request.getTimeSlotId());
        if (slot == null) {
            throw new BusinessException(404, "Time slot not found");
        }

        // 4. 验证日期不能是过去
        if (request.getBookingDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "Cannot book for past dates");
        }

        // 5. 检查是否重复预约（同一座位+日期+时段已有活跃预约）
        int existingCount = bookingMapper.countActiveBySeatDateSlot(
                request.getSeatId(),
                request.getBookingDate(),
                request.getTimeSlotId()
        );
        if (existingCount > 0) {
            throw new BusinessException(400, "Seat is already booked for this time slot");
        }

        // 6. 创建预约
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setSeatId(request.getSeatId());
        booking.setRoomId(request.getRoomId());
        booking.setTimeSlotId(request.getTimeSlotId());
        booking.setBookingDate(request.getBookingDate());
        booking.setStatus("CONFIRMED");
        bookingMapper.insert(booking);

        // 7. 返回预约详情
        return buildBookingVO(booking);
    }

    @Override
    @Transactional
    public void checkIn(Long bookingId, Long userId) {
        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BusinessException(404, "Booking not found");
        }

        // 校验本人预约（或管理员）
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(403, "Cannot check in for another user's booking");
        }

        // 状态必须为 CONFIRMED
        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new BusinessException(400, "Only confirmed bookings can check in. Current status: " + booking.getStatus());
        }

        // 日期必须是今天
        if (!booking.getBookingDate().equals(LocalDate.now())) {
            throw new BusinessException(400, "Can only check in on the booking date");
        }

        booking.setStatus("CHECKED_IN");
        booking.setCheckInTime(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BusinessException(404, "Booking not found");
        }

        // 校验权限：本人或管理员
        if (!booking.getUserId().equals(userId)) {
            // 这里简化处理，Controller 层做管理员判断
            throw new BusinessException(403, "Cannot cancel another user's booking");
        }

        // 只有 CONFIRMED 或 CHECKED_IN 状态可以取消
        if (!"CONFIRMED".equals(booking.getStatus()) && !"CHECKED_IN".equals(booking.getStatus())) {
            throw new BusinessException(400, "Cannot cancel booking with status: " + booking.getStatus());
        }

        // 不能取消过去日期的预约
        if (booking.getBookingDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "Cannot cancel past bookings");
        }

        booking.setStatus("CANCELLED");
        booking.setCancelTime(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }

    @Override
    public IPage<BookingVO> getMyBookings(Long userId, int page, int size, String status) {
        Page<BookingVO> pageParam = new Page<>(page, size);
        return bookingMapper.selectUserBookings(pageParam, userId, status);
    }

    @Override
    public List<BookingVO> getCalendar(Long roomId, LocalDate date) {
        if (roomMapper.selectById(roomId) == null) {
            throw new BusinessException(404, "Room not found");
        }
        return bookingMapper.selectCalendarByRoomDate(roomId, date);
    }

    @Override
    public IPage<BookingVO> getAllBookings(int page, int size, Long roomId, String status, LocalDate bookingDate) {
        Page<BookingVO> pageParam = new Page<>(page, size);
        return bookingMapper.selectAllBookings(pageParam, roomId, status, bookingDate);
    }

    /**
     * 构建 BookingVO（包含关联的名称信息）
     */
    private BookingVO buildBookingVO(Booking booking) {
        BookingVO vo = new BookingVO();
        vo.setId(booking.getId());
        vo.setUserId(booking.getUserId());
        vo.setSeatId(booking.getSeatId());
        vo.setRoomId(booking.getRoomId());
        vo.setTimeSlotId(booking.getTimeSlotId());
        vo.setBookingDate(booking.getBookingDate());
        vo.setStatus(booking.getStatus());
        vo.setCheckInTime(booking.getCheckInTime());
        vo.setCancelTime(booking.getCancelTime());
        vo.setCreateTime(booking.getCreateTime());

        // 查询关联名称
        Seat seat = seatMapper.selectById(booking.getSeatId());
        if (seat != null) {
            vo.setSeatNumber(seat.getSeatNumber());
        }

        com.studyroom.booking.entity.Room room = roomMapper.selectById(booking.getRoomId());
        if (room != null) {
            vo.setRoomName(room.getName());
        }

        TimeSlot slot = timeSlotMapper.selectById(booking.getTimeSlotId());
        if (slot != null) {
            vo.setSlotName(slot.getSlotName());
            vo.setStartTime(slot.getStartTime().toString());
            vo.setEndTime(slot.getEndTime().toString());
        }

        return vo;
    }
}
