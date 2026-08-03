package com.gamemonitor.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * AI 分析请求: 选择游戏与时间范围
 */
@Data
public class AnalyzeRequest {

    @NotNull(message = "请选择要分析的游戏")
    private Long gameId;

    /** 开始日期, 可为空(默认取最早数据) */
    private LocalDate startDate;

    /** 结束日期, 可为空(默认取最新数据) */
    private LocalDate endDate;
}
