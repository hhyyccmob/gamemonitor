package com.gamemonitor.config;

import com.gamemonitor.entity.User;
import com.gamemonitor.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 数据初始化: 首次启动时预置默认账号(管理员/运营)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        List<User> users = Arrays.asList(
                new User("admin", encoder.encode("admin123"), "ADMIN"),
                new User("operator", encoder.encode("123456"), "OPERATOR")
        );
        for (User user : users) {
            userMapper.insert(user);
        }
        System.out.println("[GameMonitor] 已初始化默认账号: admin/admin123 (管理员), operator/123456 (运营)");
    }
}
