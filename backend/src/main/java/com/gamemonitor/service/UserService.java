package com.gamemonitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamemonitor.common.BusinessException;
import com.gamemonitor.entity.User;
import com.gamemonitor.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public User findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public boolean checkPassword(String rawPassword, String encoded) {
        return encoder.matches(rawPassword, encoded);
    }

    public List<User> listAll() {
        return userMapper.selectList(null);
    }

    public void create(User user) {
        if (findByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        user.setId(null);
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRole(user.getRole() == null ? "OPERATOR" : user.getRole());
        userMapper.insert(user);
    }

    public void update(Long id, User user) {
        User exist = userMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "用户不存在");
        }
        exist.setRole(user.getRole());
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            exist.setPassword(encoder.encode(user.getPassword()));
        }
        userMapper.updateById(exist);
    }

    public void delete(Long id) {
        if (id == null || userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        userMapper.deleteById(id);
    }
}
