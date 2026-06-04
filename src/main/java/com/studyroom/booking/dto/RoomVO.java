package com.studyroom.booking.dto;

import lombok.Data;

@Data
public class RoomVO {

    private Long id;
    private String name;
    private String location;
    private Integer capacity;
    private String description;
    private String imageUrl;
    private Integer status;
    /** 可用座位数 */
    private Integer availableSeats;
}
