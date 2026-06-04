package com.studyroom.booking.config;

import com.studyroom.booking.entity.Room;
import com.studyroom.booking.entity.Seat;
import com.studyroom.booking.entity.TimeSlot;
import com.studyroom.booking.entity.User;
import com.studyroom.booking.mapper.RoomMapper;
import com.studyroom.booking.mapper.SeatMapper;
import com.studyroom.booking.mapper.TimeSlotMapper;
import com.studyroom.booking.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * 首次启动时自动插入种子数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private TimeSlotMapper timeSlotMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initTimeSlots();
        initUsers();
        initRooms();
    }

    private void initTimeSlots() {
        if (timeSlotMapper.selectCount(null) > 0) {
            return;
        }
        log.info("Initializing time slots...");

        TimeSlot morning = new TimeSlot();
        morning.setSlotName("上午");
        morning.setStartTime(LocalTime.of(8, 0));
        morning.setEndTime(LocalTime.of(12, 0));
        morning.setSortOrder(1);
        timeSlotMapper.insert(morning);

        TimeSlot afternoon = new TimeSlot();
        afternoon.setSlotName("下午");
        afternoon.setStartTime(LocalTime.of(13, 0));
        afternoon.setEndTime(LocalTime.of(17, 0));
        afternoon.setSortOrder(2);
        timeSlotMapper.insert(afternoon);

        TimeSlot evening = new TimeSlot();
        evening.setSlotName("晚上");
        evening.setStartTime(LocalTime.of(18, 0));
        evening.setEndTime(LocalTime.of(22, 0));
        evening.setSortOrder(3);
        timeSlotMapper.insert(evening);

        log.info("3 time slots created.");
    }

    private void initUsers() {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        log.info("Initializing users...");

        // Admin
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setRole("ADMIN");
        admin.setStatus(1);
        userMapper.insert(admin);

        // Student 1
        User student1 = new User();
        student1.setUsername("student1");
        student1.setPassword(passwordEncoder.encode("123456"));
        student1.setRealName("张三");
        student1.setPhone("13800138001");
        student1.setEmail("zhangsan@example.com");
        student1.setRole("USER");
        student1.setStatus(1);
        userMapper.insert(student1);

        // Student 2
        User student2 = new User();
        student2.setUsername("student2");
        student2.setPassword(passwordEncoder.encode("123456"));
        student2.setRealName("李四");
        student2.setPhone("13800138002");
        student2.setEmail("lisi@example.com");
        student2.setRole("USER");
        student2.setStatus(1);
        userMapper.insert(student2);

        log.info("3 users created (admin, student1, student2).");
    }

    private void initRooms() {
        if (roomMapper.selectCount(null) > 0) {
            return;
        }
        log.info("Initializing rooms and seats...");

        // Room A
        Room roomA = createRoom("静阅室 A", "图书馆 2楼 东侧", 20, "安静自习环境，独立书桌，适合深度专注", 1);
        createSeatsForRoom(roomA.getId(), 20, "A");

        // Room B
        Room roomB = createRoom("研讨室 B", "图书馆 3楼 西侧", 12, "适合小组讨论，配白板", 1);
        createSeatsForRoom(roomB.getId(), 12, "B");

        // Room C
        Room roomC = createRoom("多媒体室 C", "教学楼 1楼", 8, "配备电脑和投影仪", 1);
        createSeatsForRoom(roomC.getId(), 8, "C");

        // Room D
        Room roomD = createRoom("开放学习区 D", "图书馆 1楼", 30, "开放式空间，随到随学的氛围", 1);
        createSeatsForRoom(roomD.getId(), 30, "D");

        log.info("4 rooms with 70 seats created.");
    }

    private Room createRoom(String name, String location, int capacity, String description, int status) {
        Room room = new Room();
        room.setName(name);
        room.setLocation(location);
        room.setCapacity(capacity);
        room.setDescription(description);
        room.setStatus(status);
        roomMapper.insert(room);
        return room;
    }

    private void createSeatsForRoom(Long roomId, int count, String prefix) {
        for (int i = 1; i <= count; i++) {
            Seat seat = new Seat();
            seat.setRoomId(roomId);
            seat.setSeatNumber(prefix + "-" + String.format("%02d", i));
            seat.setStatus(1);
            seatMapper.insert(seat);
        }
    }
}
