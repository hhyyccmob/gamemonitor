package com.gamemonitor.service;

import com.gamemonitor.mapper.GameDataMapper;
import com.gamemonitor.mapper.GameMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard 数据服务
 */
@Service
public class DashboardService {

    @Autowired
    private GameDataMapper gameDataMapper;

    @Autowired
    private GameMapper gameMapper;

    private LocalDate defaultStart() {
        return LocalDate.now().minusDays(29);
    }

    /**
     * 核心 KPI 汇总
     */
    public Map<String, Object> overview(Long gameId, LocalDate start, LocalDate end) {
        LocalDate s = start != null ? start : defaultStart();
        LocalDate e = end != null ? end : LocalDate.now();
        List<Map<String, Object>> rows = gameDataMapper.aggregateByDate(gameId, s, e);

        long userCount = 0;
        long newUser = 0;
        long activeUser = 0;
        BigDecimal income = BigDecimal.ZERO;
        if (!rows.isEmpty()) {
            Map<String, Object> last = rows.get(rows.size() - 1);
            userCount = ((Number) last.get("user_count")).longValue();
            for (Map<String, Object> row : rows) {
                newUser += ((Number) row.get("new_user_count")).longValue();
                activeUser += ((Number) row.get("active_user_count")).longValue();
                income = income.add((BigDecimal) row.get("income"));
            }
        }
        long gameCount = gameMapper.selectCount(null);

        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userCount);
        result.put("newUserCount", newUser);
        result.put("activeUserCount", activeUser);
        result.put("income", income);
        result.put("gameCount", gameCount);
        return result;
    }

    /**
     * 按日期趋势数据
     */
    public List<Map<String, Object>> trend(Long gameId, LocalDate start, LocalDate end) {
        LocalDate s = start != null ? start : defaultStart();
        LocalDate e = end != null ? end : LocalDate.now();
        return gameDataMapper.aggregateByDate(gameId, s, e);
    }

    /**
     * 按游戏分布数据
     */
    public List<Map<String, Object>> distribution(Long gameId, LocalDate start, LocalDate end) {
        LocalDate s = start != null ? start : defaultStart();
        LocalDate e = end != null ? end : LocalDate.now();
        return gameDataMapper.aggregateByGame(gameId, s, e);
    }
}
