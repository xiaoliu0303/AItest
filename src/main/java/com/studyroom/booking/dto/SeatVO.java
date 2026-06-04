package com.studyroom.booking.dto;

import lombok.Data;

@Data
public class SeatVO {

    private Long id;
    private Long roomId;
    private String seatNumber;
    /** 1=available, 0=maintenance */
    private Integer status;
    /** 该座位在指定日期/时段的预约状态: null=可预约, booking info if booked */
    private String bookingStatus;
    private Long bookingId;
}
