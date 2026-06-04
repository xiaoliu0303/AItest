package com.studyroom.booking.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingVO {

    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private Long seatId;
    private String seatNumber;
    private Long roomId;
    private String roomName;
    private Long timeSlotId;
    private String slotName;
    private String startTime;
    private String endTime;
    private LocalDate bookingDate;
    private String status;
    private LocalDateTime checkInTime;
    private LocalDateTime cancelTime;
    private LocalDateTime createTime;
}
