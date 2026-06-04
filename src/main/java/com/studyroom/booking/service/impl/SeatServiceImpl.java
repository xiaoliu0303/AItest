package com.studyroom.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.dto.BookingVO;
import com.studyroom.booking.dto.SeatVO;
import com.studyroom.booking.entity.Seat;
import com.studyroom.booking.mapper.BookingMapper;
import com.studyroom.booking.mapper.RoomMapper;
import com.studyroom.booking.mapper.SeatMapper;
import com.studyroom.booking.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Override
    public List<SeatVO> listByRoom(Long roomId, LocalDate date, Long timeSlotId) {
        if (roomMapper.selectById(roomId) == null) {
            throw new BusinessException(404, "Room not found");
        }

        // 查询该自习室所有座位
        LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Seat::getRoomId, roomId)
               .orderByAsc(Seat::getSeatNumber);
        List<Seat> seats = seatMapper.selectList(wrapper);

        // 如果指定了日期，查询当天的预约记录
        Map<Long, BookingVO> bookingMap = null;
        if (date != null) {
            List<BookingVO> bookings = bookingMapper.selectCalendarByRoomDate(roomId, date);
            if (timeSlotId != null) {
                // 只保留指定时段的预约
                bookings = bookings.stream()
                        .filter(b -> b.getTimeSlotId().equals(timeSlotId))
                        .collect(Collectors.toList());
            }
            bookingMap = bookings.stream()
                    .collect(Collectors.toMap(BookingVO::getSeatId, b -> b, (a, b) -> a));
        }

        // 组装结果
        List<SeatVO> result = new ArrayList<>();
        for (Seat seat : seats) {
            SeatVO vo = new SeatVO();
            vo.setId(seat.getId());
            vo.setRoomId(seat.getRoomId());
            vo.setSeatNumber(seat.getSeatNumber());
            vo.setStatus(seat.getStatus());

            if (bookingMap != null && bookingMap.containsKey(seat.getId())) {
                BookingVO booking = bookingMap.get(seat.getId());
                vo.setBookingStatus("BOOKED");
                vo.setBookingId(booking.getId());
            }

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<Seat> batchCreate(Long roomId, int count, String prefix) {
        if (roomMapper.selectById(roomId) == null) {
            throw new BusinessException(404, "Room not found");
        }

        if (prefix == null || prefix.isEmpty()) {
            prefix = "";
        }

        // 查询已有最大编号
        LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Seat::getRoomId, roomId)
               .orderByDesc(Seat::getSeatNumber);
        List<Seat> existing = seatMapper.selectList(wrapper);

        int startNum = 1;
        if (!existing.isEmpty()) {
            String lastNum = existing.get(0).getSeatNumber();
            // 尝试从座位号中提取数字
            String numStr = lastNum.replaceAll("[^0-9]", "");
            if (!numStr.isEmpty()) {
                startNum = Integer.parseInt(numStr) + 1;
            } else {
                startNum = existing.size() + 1;
            }
        }

        List<Seat> newSeats = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Seat seat = new Seat();
            seat.setRoomId(roomId);
            seat.setSeatNumber(prefix + String.format("%02d", startNum + i));
            seat.setStatus(1);
            seatMapper.insert(seat);
            newSeats.add(seat);
        }

        // 更新自习室容量
        int totalSeats = existing.size() + count;
        roomMapper.selectById(roomId);
        com.studyroom.booking.entity.Room room = roomMapper.selectById(roomId);
        room.setCapacity(totalSeats);
        roomMapper.updateById(room);

        return newSeats;
    }

    @Override
    public Seat updateSeat(Seat seat) {
        Seat existing = seatMapper.selectById(seat.getId());
        if (existing == null) {
            throw new BusinessException(404, "Seat not found");
        }
        seatMapper.updateById(seat);
        return seatMapper.selectById(seat.getId());
    }

    @Override
    public void deleteSeat(Long id) {
        Seat existing = seatMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "Seat not found");
        }
        seatMapper.deleteById(id);
        // 更新自习室容量
        com.studyroom.booking.entity.Room room = roomMapper.selectById(existing.getRoomId());
        if (room != null) {
            int count = seatMapper.countAvailableByRoomId(existing.getRoomId());
            LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Seat::getRoomId, existing.getRoomId());
            int total = seatMapper.selectCount(wrapper).intValue();
            room.setCapacity(total);
            roomMapper.updateById(room);
        }
    }
}
