package com.gamemonitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemonitor.common.BusinessException;
import com.gamemonitor.entity.Game;
import com.gamemonitor.entity.GameData;
import com.gamemonitor.mapper.GameDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 游戏数据服务
 */
@Service
public class GameDataService {

  @Autowired
  private GameDataMapper gameDataMapper;

  @Autowired
  private GameService gameService;

  public Page<GameData> page(int page, int size, Long gameId, LocalDate start, LocalDate end) {
    LambdaQueryWrapper<GameData> wrapper = new LambdaQueryWrapper<>();
    if (gameId != null) {
      wrapper.eq(GameData::getGameId, gameId);
    }
    if (start != null) {
      wrapper.ge(GameData::getDate, start);
    }
    if (end != null) {
      wrapper.le(GameData::getDate, end);
    }
    wrapper.orderByDesc(GameData::getDate);
    Page<GameData> result = gameDataMapper.selectPage(new Page<>(page, size), wrapper);
    fillGameName(result.getRecords());
    return result;
  }

  public void fillGameName(List<GameData> records) {
    if (records == null || records.isEmpty()) {
      return;
    }
    Map<Long, String> nameMap = gameService.listAll().stream()
        .collect(Collectors.toMap(Game::getId, Game::getName, (a, b) -> a));
    records.forEach(r -> r.setGameName(nameMap.get(r.getGameId())));
  }

  public GameData create(GameData data) {
    validate(data);
    data.setId(null);
    gameDataMapper.insert(data);
    return data;
  }

  public void update(Long id, GameData data) {
    validate(data);
    data.setId(id);
    if (gameDataMapper.updateById(data) == 0) {
      throw new BusinessException(404, "数据记录不存在");
    }
  }

  public void delete(Long id) {
    if (gameDataMapper.deleteById(id) == 0) {
      throw new BusinessException(404, "数据记录不存在");
    }
  }

  private void validate(GameData data) {
    if (data.getGameId() == null || gameService.getById(data.getGameId()) == null) {
      throw new BusinessException("请选择有效的游戏");
    }
    if (data.getDate() == null) {
      throw new BusinessException("统计日期不能为空");
    }
    if (data.getUserCount() == null) {
      data.setUserCount(0);
    }
    if (data.getNewUserCount() == null) {
      data.setNewUserCount(0);
    }
    if (data.getActiveUserCount() == null) {
      data.setActiveUserCount(0);
    }
    if (data.getIncome() == null) {
      data.setIncome(java.math.BigDecimal.ZERO);
    }
  }
}
