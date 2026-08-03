package com.gamemonitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 游戏信息
 */
@Data
@TableName("game")
public class Game {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 游戏类型: MOBA / 射击 / 角色扮演 等 */
    private String type;

    /** 上线状态: 已上线 / 内测 / 已停运 */
    private String status;

    private LocalDateTime createTime;
}
