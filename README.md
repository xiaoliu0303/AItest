# 📚 共享自习室预约系统 (Study Room Booking System)

基于 Spring Boot + MyBatis-Plus 的共享自习室在线预约管理系统，支持自习室浏览、座位选择、时段预约、签到签退，以及管理员后台管理。

## 🛠 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 1.8 | 运行环境 |
| Spring Boot | 2.7.18 | 核心框架 |
| Spring Security | 2.7.18 | 认证授权（JWT 无状态） |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0 | 关系数据库 |
| JJWT | 0.9.1 | JWT Token 生成与解析 |
| Lombok | — | 代码简化 |
| Maven | 3.x | 项目构建 |

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.x
- MySQL 8.0

### 1. 创建数据库

```bash
mysql -u root -p < db/init.sql
```

这会在 MySQL 中创建 `study_room_booking` 数据库及所有表。

### 2. 修改配置

编辑 [src/main/resources/application-dev.yml](src/main/resources/application-dev.yml)，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/study_room_booking?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8
    username: root        # 你的数据库用户名
    password: 123456      # 你的数据库密码
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn package -DskipTests
java -jar target/study-room-booking-1.0.0.jar
```

启动后在浏览器访问：**http://localhost:8080**

### 4. 默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | `admin` | `admin123` | 系统管理员，可访问后台管理 |
| 普通用户 | `student1` | `123456` | 测试用户 |
| 普通用户 | `student2` | `123456` | 测试用户 |

> 首次启动时 `DataInitializer` 会自动插入种子数据（仅在相关表为空时执行）。

## 📁 项目结构

```
src/
├── main/java/com/studyroom/booking/
│   ├── StudyRoomBookingApplication.java  # 启动入口
│   ├── common/                           # 通用类（Result, PageResult, BusinessException）
│   ├── config/                           # 配置类（Security, CORS, MyBatis-Plus, 数据初始化）
│   ├── controller/                       # REST 控制器
│   │   ├── AuthController.java           # 登录/注册
│   │   ├── BookingController.java        # 预约管理
│   │   ├── RoomController.java           # 自习室管理
│   │   ├── SeatController.java           # 座位管理
│   │   ├── TimeSlotController.java       # 时段管理
│   │   └── UserController.java           # 管理员用户管理
│   ├── dto/                              # 数据传输对象
│   ├── entity/                           # 数据库实体
│   ├── handler/                          # 全局异常处理
│   ├── mapper/                           # MyBatis-Plus Mapper 接口
│   ├── security/                         # JWT 认证过滤器 & 工具类
│   └── service/                          # 业务逻辑层
│       └── impl/                         # 实现类
├── main/resources/
│   ├── application.yml                   # 主配置
│   ├── application-dev.yml               # 开发环境配置
│   ├── mapper/                           # MyBatis XML 映射文件
│   └── static/                           # 前端静态页面
│       ├── index.html                    # 首页
│       ├── login.html                    # 登录页
│       ├── register.html                 # 注册页
│       ├── css/                          # 样式文件
│       ├── js/                           # JS 脚本（api.js, utils.js）
│       └── pages/                        # 子页面
│           ├── room-detail.html          # 自习室详情
│           ├── my-bookings.html          # 我的预约
│           └── admin/                    # 管理后台
│               ├── dashboard.html        # 仪表盘
│               ├── rooms.html            # 自习室管理
│               └── bookings.html         # 预约管理
└── db/
    └── init.sql                          # 数据库初始化脚本
```

## 🔌 API 接口

### 认证接口 `/api/auth`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/auth/login` | 用户登录 | 公开 |
| POST | `/api/auth/register` | 用户注册 | 公开 |
| GET | `/api/auth/me` | 获取当前用户信息 | 登录用户 |

### 自习室接口 `/api/rooms`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/rooms` | 自习室列表（分页） | 登录用户 |
| GET | `/api/rooms/{id}` | 自习室详情（含座位） | 登录用户 |
| POST | `/api/rooms` | 创建自习室 | 管理员 |
| PUT | `/api/rooms/{id}` | 更新自习室 | 管理员 |
| DELETE | `/api/rooms/{id}` | 删除自习室 | 管理员 |

### 座位接口 `/api/seats`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/rooms/{roomId}/seats` | 自习室座位列表 | 登录用户 |
| POST | `/api/rooms/{roomId}/seats` | 批量创建座位 | 管理员 |
| PUT | `/api/seats/{id}` | 更新座位 | 管理员 |
| DELETE | `/api/seats/{id}` | 删除座位 | 管理员 |

### 时段接口 `/api/timeslots`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/timeslots` | 获取所有时段 | 登录用户 |

### 预约接口 `/api/bookings`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/bookings` | 创建预约 | 登录用户 |
| GET | `/api/bookings/my` | 我的预约列表 | 登录用户 |
| GET | `/api/bookings/calendar` | 日历视图 | 登录用户 |
| PUT | `/api/bookings/{id}/checkin` | 签到 | 登录用户 |
| PUT | `/api/bookings/{id}/cancel` | 取消预约 | 登录用户 |
| GET | `/api/bookings` | 所有预约列表 | 管理员 |
| PUT | `/api/bookings/{id}/cancel-admin` | 管理员取消预约 | 管理员 |

### 管理员接口 `/api/admin`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/admin/statistics` | 仪表盘统计 | 管理员 |
| GET | `/api/admin/users` | 用户列表（分页） | 管理员 |
| GET | `/api/admin/users/{id}` | 获取单个用户 | 管理员 |
| POST | `/api/admin/users` | 创建用户 | 管理员 |
| PUT | `/api/admin/users/{id}` | 更新用户 | 管理员 |
| DELETE | `/api/admin/users/{id}` | 删除用户 | 管理员 |

## 🔐 认证说明

系统使用 **JWT（JSON Web Token）** 进行无状态认证：

1. 调用 `POST /api/auth/login` 获取 token
2. 后续请求在 Header 中携带：`Authorization: Bearer <token>`
3. Token 有效期 24 小时
4. 角色分为 `USER`（普通用户）和 `ADMIN`（管理员）

## 💾 数据库表

| 表名 | 说明 |
|------|------|
| `user` | 用户表（用户名、密码、角色、状态） |
| `room` | 自习室表（名称、位置、容量、状态） |
| `seat` | 座位表（编号、状态，关联自习室） |
| `time_slot` | 时段表（名称、开始/结束时间） |
| `booking` | 预约表（用户、座位、时段、日期、状态） |

## 📋 功能清单

- [x] 用户注册/登录（JWT）
- [x] 自习室浏览与搜索
- [x] 座位查看与可用性展示
- [x] 时段预约（上午/下午/晚上）
- [x] 签到签退
- [x] 取消预约
- [x] 管理仪表盘（统计数据）
- [x] 管理员 CRUD 自习室
- [x] 管理员 CRUD 座位
- [x] 管理员 CRUD 用户
- [x] 管理员管理所有预约
- [x] 角色权限控制（USER / ADMIN）

## 🎨 前端页面

| 页面 | 路径 | 说明 |
|------|------|------|
| 首页 | `/index.html` | 自习室列表展示 |
| 登录 | `/login.html` | 用户登录 |
| 注册 | `/register.html` | 用户注册 |
| 自习室详情 | `/pages/room-detail.html` | 座位选择与预约 |
| 我的预约 | `/pages/my-bookings.html` | 预约列表管理 |
| 管理仪表盘 | `/pages/admin/dashboard.html` | 统计数据 + 用户管理 |
| 自习室管理 | `/pages/admin/rooms.html` | 自习室与座位维护 |
| 预约管理 | `/pages/admin/bookings.html` | 所有预约管理 |

## ⚙️ 配置参数

| 参数 | 默认值 | 说明 |
|------|--------|------|
| `server.port` | 8080 | 服务端口 |
| `spring.profiles.active` | dev | 激活的配置 |
| `jwt.secret` | (见配置文件) | JWT 签名密钥 |
| `jwt.expiration` | 86400000 (24h) | Token 有效期（毫秒） |
