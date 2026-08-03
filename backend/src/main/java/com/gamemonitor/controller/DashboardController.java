package com.gamemonitor.controller;

import com.gamemonitor.common.Result;
import com.gamemonitor.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Dashboard 数据接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 核心 KPI 汇总
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam(required = false) Long gameId,
                                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
                                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(dashboardService.overview(gameId, start, end));
    }

    /**
     * 按日期趋势
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(required = false) Long gameId,
                                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
                                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(dashboardService.trend(gameId, start, end));
    }

    /**
     * 按游戏分布
     */
    @GetMapping("/distribution")
    public Result<List<Map<String, Object>>> distribution(@RequestParam(required = false) Long gameId,
                                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
                                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(dashboardService.distribution(gameId, start, end));
    }
}
