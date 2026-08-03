package com.gamemonitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 分析报告
 */
@Data
@TableName("ai_report")
public class AiReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long gameId;

    /** 分析报告内容 */
    private String content;

    private LocalDateTime createTime;

    /** 非表字段: 游戏名称(展示用) */
    @TableField(exist = false)
    private String gameName;
}
