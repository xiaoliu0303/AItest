package com.studyroom.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.common.PageResult;
import com.studyroom.booking.common.Result;
import com.studyroom.booking.dto.BookingRequest;
import com.studyroom.booking.dto.BookingVO;
import com.studyroom.booking.security.CustomUserDetails;
import com.studyroom.booking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /** 创建预约 */
    @PostMapping
    public Result<BookingVO> create(@Valid @RequestBody BookingRequest request) {
        Long userId = getCurrentUserId();
        BookingVO vo = bookingService.createBooking(userId, request);
        return Result.success(vo);
    }

    /** 我的预约列表 */
    @GetMapping("/my")
    public PageResult<BookingVO> myBookings(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String status) {
        Long userId = getCurrentUserId();
        IPage<BookingVO> result = bookingService.getMyBookings(userId, page, size, status);
        return PageResult.success(result.getRecords(), result.getTotal(), page, size);
    }

    /** 自习室日历 */
    @GetMapping("/calendar")
    public Result<List<BookingVO>> calendar(@RequestParam Long roomId,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(bookingService.getCalendar(roomId, date));
    }

    /** 签到 */
    @PutMapping("/{id}/checkin")
    public Result<Void> checkIn(@PathVariable Long id) {
        bookingService.checkIn(id, getCurrentUserId());
        return Result.success();
    }

    /** 取消预约 */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        bookingService.cancelBooking(id, getCurrentUserId());
        return Result.success();
    }

    /** 管理员查询所有预约 */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResult<BookingVO> listAll(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) Long roomId,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(required = false)
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate) {
        IPage<BookingVO> result = bookingService.getAllBookings(page, size, roomId, status, bookingDate);
        return PageResult.success(result.getRecords(), result.getTotal(), page, size);
    }

    /** 管理员取消任意预约 */
    @PutMapping("/{id}/cancel-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancelByAdmin(@PathVariable Long id) {
        bookingService.cancelBooking(id, getCurrentUserId());
        return Result.success();
    }

    /** 从 SecurityContext 获取当前用户ID */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getDetails() instanceof CustomUserDetails)) {
            throw new BusinessException(401, "Not authenticated");
        }
        return ((CustomUserDetails) auth.getDetails()).getUserId();
    }
}
