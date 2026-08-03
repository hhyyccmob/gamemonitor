package com.gamemonitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemonitor.common.BusinessException;
import com.gamemonitor.entity.Game;
import com.gamemonitor.mapper.GameMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 游戏信息服务
 */
@Service
public class GameService {

    @Autowired
    private GameMapper gameMapper;

    public Page<Game> page(int page, int size, String name, String type, String status) {
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Game::getName, name);
        }
        if (StringUtils.hasText(type)) {
            wrapper.eq(Game::getType, type);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Game::getStatus, status);
        }
        wrapper.orderByDesc(Game::getId);
        return gameMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Game> listAll() {
        return gameMapper.selectList(null);
    }

    public Game getById(Long id) {
        return gameMapper.selectById(id);
    }

    public Game create(Game game) {
        validate(game);
        game.setId(null);
        gameMapper.insert(game);
        return game;
    }

    public void update(Long id, Game game) {
        validate(game);
        game.setId(id);
        if (gameMapper.updateById(game) == 0) {
            throw new BusinessException(404, "游戏不存在");
        }
    }

    public void delete(Long id) {
        if (gameMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "游戏不存在");
        }
    }

    private void validate(Game game) {
        if (!StringUtils.hasText(game.getName())) {
            throw new BusinessException("游戏名称不能为空");
        }
        if (!StringUtils.hasText(game.getType())) {
            throw new BusinessException("游戏类型不能为空");
        }
        if (!StringUtils.hasText(game.getStatus())) {
            game.setStatus("已上线");
        }
    }
}
