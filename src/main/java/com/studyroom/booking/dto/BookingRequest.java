package com.studyroom.booking.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class BookingRequest {

    @NotNull(message = "Seat ID cannot be empty")
    private Long seatId;

    @NotNull(message = "Room ID cannot be empty")
    private Long roomId;

    @NotNull(message = "Time slot ID cannot be empty")
    private Long timeSlotId;

    @NotNull(message = "Booking date cannot be empty")
    private LocalDate bookingDate;
}
