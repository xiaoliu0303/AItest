package com.studyroom.booking.controller;

import com.studyroom.booking.common.Result;
import com.studyroom.booking.dto.LoginRequest;
import com.studyroom.booking.dto.LoginResponse;
import com.studyroom.booking.dto.RegisterRequest;
import com.studyroom.booking.security.CustomUserDetails;
import com.studyroom.booking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request.getUsername(), request.getPassword());
        return Result.success(response);
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails details = (CustomUserDetails) auth.getDetails();

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", details.getUserId());
        userInfo.put("username", details.getUsername());
        userInfo.put("role", details.getRole());
        return Result.success(userInfo);
    }
}
