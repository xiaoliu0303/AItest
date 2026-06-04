package com.studyroom.booking.service;

import com.studyroom.booking.dto.SeatVO;
import com.studyroom.booking.entity.Seat;

import java.time.LocalDate;
import java.util.List;

public interface SeatService {

    /** 查询自习室的所有座位（含指定日期的预约状态） */
    List<SeatVO> listByRoom(Long roomId, LocalDate date, Long timeSlotId);

    /** 批量创建座位 */
    List<Seat> batchCreate(Long roomId, int count, String prefix);

    /** 更新座位 */
    Seat updateSeat(Seat seat);

    /** 删除座位 */
    void deleteSeat(Long id);
}
