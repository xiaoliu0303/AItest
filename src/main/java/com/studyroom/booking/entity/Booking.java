package com.studyroom.booking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("booking")
public class Booking {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long seatId;

    private Long roomId;

    private Long timeSlotId;

    private LocalDate bookingDate;

    /** CONFIRMED | CHECKED_IN | COMPLETED | CANCELLED */
    private String status;

    @TableField("check_in_time")
    private LocalDateTime checkInTime;

    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
