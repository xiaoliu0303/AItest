package com.studyroom.booking.controller;

import com.studyroom.booking.common.Result;
import com.studyroom.booking.entity.TimeSlot;
import com.studyroom.booking.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/timeslots")
public class TimeSlotController {

    @Autowired
    private TimeSlotService timeSlotService;

    @GetMapping
    public Result<List<TimeSlot>> list() {
        return Result.success(timeSlotService.listAll());
    }
}
