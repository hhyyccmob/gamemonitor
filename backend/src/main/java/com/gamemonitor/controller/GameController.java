package com.gamemonitor.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemonitor.common.Result;
import com.gamemonitor.entity.Game;
import com.gamemonitor.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 游戏信息接口
 */
@RestController
@RequestMapping("/api/games")
public class GameController {

    @Autowired
    private GameService gameService;

    /**
     * 分页查询(支持名称/类型/状态筛选)
     */
    @GetMapping
    public Result<Page<Game>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) String type,
                                   @RequestParam(required = false) String status) {
        return Result.success(gameService.page(page, size, name, type, status));
    }

    /**
     * 全部游戏(下拉框用)
     */
    @GetMapping("/all")
    public Result<List<Game>> all() {
        return Result.success(gameService.listAll());
    }

    @PostMapping
    public Result<Game> create(@RequestBody Game game) {
        return Result.success(gameService.create(game));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Game game) {
        gameService.update(id, game);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        gameService.delete(id);
        return Result.success();
    }
}
