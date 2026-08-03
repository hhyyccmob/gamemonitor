package com.gamemonitor.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemonitor.common.Result;
import com.gamemonitor.entity.GameData;
import com.gamemonitor.service.GameDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 游戏数据接口
 */
@RestController
@RequestMapping("/api/game-data")
public class GameDataController {

    @Autowired
    private GameDataService gameDataService;

    /**
     * 分页查询(支持按游戏/日期范围筛选)
     */
    @GetMapping
    public Result<Page<GameData>> page(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) Long gameId,
                                       @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
                                       @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(gameDataService.page(page, size, gameId, start, end));
    }

    @PostMapping
    public Result<GameData> create(@RequestBody GameData data) {
        return Result.success(gameDataService.create(data));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody GameData data) {
        gameDataService.update(id, data);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        gameDataService.delete(id);
        return Result.success();
    }
}
