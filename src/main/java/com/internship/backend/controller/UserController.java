package com.internship.backend.controller;

import com.internship.backend.entity.User;
import com.internship.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            result.put("code", 400);
            result.put("message", "用户名已存在");
            return result;
        }

        // 补全字段
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        if (user.getRole() == null) user.setRole(0); // 默认学生

        // 保存
        User savedUser = userRepository.save(user);
        savedUser.setPassword(null); // 密码不返回

        result.put("code", 200);
        result.put("message", "注册成功");
        result.put("data", savedUser);
        return result;
    }
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        Map<String, Object> result = new HashMap<>();
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .map(user -> {
                    user.setPassword(null);
                    result.put("code", 200);
                    result.put("message", "登录成功");
                    result.put("data", user);
                    return result;
                })
                .orElseGet(() -> {
                    result.put("code", 401);
                    result.put("message", "用户名或密码错误");
                    return result;
                });
    }

}