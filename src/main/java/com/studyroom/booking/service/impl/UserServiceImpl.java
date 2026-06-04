package com.studyroom.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.booking.common.BusinessException;
import com.studyroom.booking.dto.LoginResponse;
import com.studyroom.booking.dto.RegisterRequest;
import com.studyroom.booking.entity.User;
import com.studyroom.booking.mapper.UserMapper;
import com.studyroom.booking.security.JwtTokenProvider;
import com.studyroom.booking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Override
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        User existing = findByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException(400, "Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole("USER");
        user.setStatus(1);

        userMapper.insert(user);
    }

    @Override
    public LoginResponse login(String username, String password) {
        User user = findByUsername(username);
        if (user == null) {
            throw new BusinessException(401, "Invalid username or password");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(403, "Account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(401, "Invalid username or password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole());

        return new LoginResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole()
        );
    }

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "User not found");
        }
        return user;
    }

    @Override
    public User createUser(User user) {
        // 检查用户名是否已存在
        User existing = findByUsername(user.getUsername());
        if (existing != null) {
            throw new BusinessException(400, "Username already exists");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 如未指定角色则默认为普通用户
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("USER");
        }

        // 如未指定状态则默认启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        userMapper.insert(user);
        return user;
    }

    @Override
    public Page<User> listUsers(int page, int size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public void updateUser(User user) {
        // 不允许修改用户名
        user.setUsername(null);
        // 如果有新密码则加密
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = getById(id);
        if ("ADMIN".equals(user.getRole())) {
            throw new BusinessException(400, "Cannot delete admin user");
        }
        userMapper.deleteById(id);
    }
}
