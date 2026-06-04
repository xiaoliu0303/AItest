package com.studyroom.booking.service;

import com.studyroom.booking.entity.TimeSlot;

import java.util.List;

public interface TimeSlotService {

    /** 获取所有时段，按 sortOrder 排序 */
    List<TimeSlot> listAll();
}
