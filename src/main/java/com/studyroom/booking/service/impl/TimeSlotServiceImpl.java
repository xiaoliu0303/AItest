package com.studyroom.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.booking.entity.TimeSlot;
import com.studyroom.booking.mapper.TimeSlotMapper;
import com.studyroom.booking.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TimeSlotServiceImpl implements TimeSlotService {

    @Autowired
    private TimeSlotMapper timeSlotMapper;

    @Override
    public List<TimeSlot> listAll() {
        LambdaQueryWrapper<TimeSlot> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(TimeSlot::getSortOrder);
        return timeSlotMapper.selectList(wrapper);
    }
}
