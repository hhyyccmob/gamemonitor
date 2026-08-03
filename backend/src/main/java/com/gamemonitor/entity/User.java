package com.gamemonitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 后台用户
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "`user`")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** 密码仅存储 BCrypt 哈希, 序列化时忽略 */
    @JsonIgnore
    private String password;

    /** 角色: ADMIN / OPERATOR */
    private String role;

    private LocalDateTime createTime;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}
