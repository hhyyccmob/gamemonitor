package com.gamemonitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 游戏运营数据统计
 */
@Data
@TableName("game_data")
public class GameData {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long gameId;

    /** 用户数量(累计) */
    private Integer userCount;

    /** 新增用户 */
    private Integer newUserCount;

    /** 活跃人数 */
    private Integer activeUserCount;

    /** 收入 */
    private BigDecimal income;

    /** 统计日期 */
    @TableField("date")
    private LocalDate date;

    /** 非表字段: 游戏名称(联查展示用) */
    @TableField(exist = false)
    private String gameName;
}
