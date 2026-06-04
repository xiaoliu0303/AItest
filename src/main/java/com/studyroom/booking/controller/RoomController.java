package com.studyroom.booking.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.common.PageResult;
import com.studyroom.booking.common.Result;
import com.studyroom.booking.dto.RoomVO;
import com.studyroom.booking.entity.Room;
import com.studyroom.booking.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public PageResult<RoomVO> list(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        Page<RoomVO> result = roomService.listRooms(page, size);
        return PageResult.success(result.getRecords(), result.getTotal(), page, size);
    }

    @GetMapping("/{id}")
    public Result<RoomVO> detail(@PathVariable Long id) {
        return Result.success(roomService.getRoomDetail(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Room> create(@RequestBody Room room) {
        return Result.success(roomService.createRoom(room));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Room> update(@PathVariable Long id, @RequestBody Room room) {
        room.setId(id);
        return Result.success(roomService.updateRoom(room));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return Result.success();
    }
}
