package com.studyroom.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.dto.RoomVO;
import com.studyroom.booking.entity.Room;
import com.studyroom.booking.mapper.RoomMapper;
import com.studyroom.booking.mapper.SeatMapper;
import com.studyroom.booking.service.RoomService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public Page<RoomVO> listRooms(int page, int size) {
        Page<Room> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getStatus, 1)
               .orderByDesc(Room::getCreateTime);

        Page<Room> roomPage = roomMapper.selectPage(pageParam, wrapper);

        // 转换为 RoomVO 并填充可用座位数
        List<RoomVO> voList = roomPage.getRecords().stream().map(room -> {
            RoomVO vo = new RoomVO();
            BeanUtils.copyProperties(room, vo);
            vo.setAvailableSeats(seatMapper.countAvailableByRoomId(room.getId()));
            return vo;
        }).collect(Collectors.toList());

        Page<RoomVO> voPage = new Page<>(page, size);
        voPage.setRecords(voList);
        voPage.setTotal(roomPage.getTotal());
        return voPage;
    }

    @Override
    public RoomVO getRoomDetail(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException(404, "Room not found");
        }
        RoomVO vo = new RoomVO();
        BeanUtils.copyProperties(room, vo);
        vo.setAvailableSeats(seatMapper.countAvailableByRoomId(room.getId()));
        return vo;
    }

    @Override
    public Room createRoom(Room room) {
        roomMapper.insert(room);
        return room;
    }

    @Override
    public Room updateRoom(Room room) {
        Room existing = roomMapper.selectById(room.getId());
        if (existing == null) {
            throw new BusinessException(404, "Room not found");
        }
        roomMapper.updateById(room);
        return roomMapper.selectById(room.getId());
    }

    @Override
    public void deleteRoom(Long id) {
        Room existing = roomMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "Room not found");
        }
        roomMapper.deleteById(id);
        // 级联删除座位由数据库 FK ON DELETE CASCADE 处理
    }
}
