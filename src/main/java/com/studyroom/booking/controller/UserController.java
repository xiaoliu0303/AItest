package com.studyroom.booking.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.common.PageResult;
import com.studyroom.booking.common.Result;
import com.studyroom.booking.entity.User;
import com.studyroom.booking.mapper.BookingMapper;
import com.studyroom.booking.mapper.RoomMapper;
import com.studyroom.booking.mapper.SeatMapper;
import com.studyroom.booking.mapper.UserMapper;
import com.studyroom.booking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private BookingMapper bookingMapper;

    /** 管理员仪表盘统计 */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();

        // 用户总数
        stats.put("totalUsers", userMapper.selectCount(null));

        // 自习室总数
        stats.put("totalRooms", roomMapper.selectCount(null));

        // 座位总数
        stats.put("totalSeats", seatMapper.selectCount(null));

        // 今日预约数
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.studyroom.booking.entity.Booking> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(com.studyroom.booking.entity.Booking::getBookingDate, LocalDate.now());
        stats.put("todayBookings", bookingMapper.selectCount(wrapper));

        return Result.success(stats);
    }

    /** 用户列表 */
    @GetMapping("/users")
    public PageResult<User> listUsers(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        Page<User> result = userService.listUsers(page, size);
        return PageResult.success(result.getRecords(), result.getTotal(), page, size);
    }

    /** 创建用户 */
    @PostMapping("/users")
    public Result<User> createUser(@RequestBody User user) {
        User created = userService.createUser(user);
        return Result.success(created);
    }

    /** 获取单个用户 */
    @GetMapping("/users/{id}")
    public Result<User> getUser(@PathVariable Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    /** 更新用户 */
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
