package com.gamemonitor.controller;

import com.gamemonitor.common.BusinessException;
import com.gamemonitor.common.Result;
import com.gamemonitor.dto.LoginRequest;
import com.gamemonitor.entity.User;
import com.gamemonitor.service.UserService;
import com.gamemonitor.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.getUsername());
        if (user == null || !userService.checkPassword(request.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    /**
     * 当前登录用户信息
     */
    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        User user = userService.findByUsername((String) request.getAttribute("username"));
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 注册(仅管理员)
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user, HttpServletRequest request) {
        requireAdmin(request);
        userService.create(user);
        return Result.success();
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!"ADMIN".equals(request.getAttribute("role"))) {
            throw new BusinessException(403, "无权限操作");
        }
    }
}
