package com.studyroom.booking.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.dto.RoomVO;
import com.studyroom.booking.entity.Room;

import java.util.List;

public interface RoomService {

    /** 分页查询自习室列表（含可用座位数） */
    Page<RoomVO> listRooms(int page, int size);

    /** 查询单个自习室详情 */
    RoomVO getRoomDetail(Long id);

    /** 创建自习室 */
    Room createRoom(Room room);

    /** 更新自习室 */
    Room updateRoom(Room room);

    /** 删除自习室 */
    void deleteRoom(Long id);
}
