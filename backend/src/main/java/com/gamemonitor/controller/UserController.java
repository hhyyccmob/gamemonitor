package com.gamemonitor.controller;

import com.gamemonitor.common.BusinessException;
import com.gamemonitor.common.Result;
import com.gamemonitor.entity.User;
import com.gamemonitor.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理接口(仅管理员)
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<List<User>> list(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(userService.listAll());
    }

    @PostMapping
    public Result<Void> create(@RequestBody User user, HttpServletRequest request) {
        requireAdmin(request);
        userService.create(user);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody User user, HttpServletRequest request) {
        requireAdmin(request);
        userService.update(id, user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        requireAdmin(request);
        userService.delete(id);
        return Result.success();
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!"ADMIN".equals(request.getAttribute("role"))) {
            throw new BusinessException(403, "无权限操作");
        }
    }
}
