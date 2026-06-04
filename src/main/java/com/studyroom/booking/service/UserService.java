package com.studyroom.booking.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.dto.LoginResponse;
import com.studyroom.booking.dto.RegisterRequest;
import com.studyroom.booking.entity.User;

public interface UserService {

    /** 用户注册 */
    void register(RegisterRequest request);

    /** 用户登录 */
    LoginResponse login(String username, String password);

    /** 根据用户名查询 */
    User findByUsername(String username);

    /** 根据ID查询 */
    User getById(Long id);

    /** 管理员查询用户列表 */
    Page<User> listUsers(int page, int size);

    /** 管理员创建用户 */
    User createUser(User user);

    /** 更新用户信息 */
    void updateUser(User user);

    /** 删除用户 */
    void deleteUser(Long id);
}
