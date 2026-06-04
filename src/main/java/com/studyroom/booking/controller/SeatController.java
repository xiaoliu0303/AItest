package com.studyroom.booking.controller;

import com.studyroom.booking.common.Result;
import com.studyroom.booking.dto.SeatVO;
import com.studyroom.booking.entity.Seat;
import com.studyroom.booking.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
public class SeatController {

    @Autowired
    private SeatService seatService;

    /** 查询自习室的所有座位 */
    @GetMapping("/api/rooms/{roomId}/seats")
    public Result<List<SeatVO>> listByRoom(@PathVariable Long roomId,
                                            @RequestParam(required = false)
                                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                            @RequestParam(required = false) Long timeSlotId) {
        return Result.success(seatService.listByRoom(roomId, date, timeSlotId));
    }

    /** 批量创建座位 */
    @PostMapping("/api/rooms/{roomId}/seats")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Seat>> batchCreate(@PathVariable Long roomId,
                                           @RequestBody Map<String, Object> body) {
        int count = body.containsKey("count") ? ((Number) body.get("count")).intValue() : 1;
        String prefix = (String) body.getOrDefault("prefix", "");
        return Result.success(seatService.batchCreate(roomId, count, prefix));
    }

    /** 更新座位 */
    @PutMapping("/api/seats/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Seat> update(@PathVariable Long id, @RequestBody Seat seat) {
        seat.setId(id);
        return Result.success(seatService.updateSeat(seat));
    }

    /** 删除座位 */
    @DeleteMapping("/api/seats/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        seatService.deleteSeat(id);
        return Result.success();
    }
}
