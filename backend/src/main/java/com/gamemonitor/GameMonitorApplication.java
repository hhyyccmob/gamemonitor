package com.gamemonitor;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.gamemonitor.mapper")
public class GameMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameMonitorApplication.class, args);
    }
}
