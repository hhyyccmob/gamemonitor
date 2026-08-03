package com.gamemonitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamemonitor.entity.AiReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AiReportMapper extends BaseMapper<AiReport> {

    /**
     * 报告列表(联查游戏名称, 按生成时间倒序)
     */
    @Select("""
            SELECT r.id, r.game_id, r.content, r.create_time, g.name AS game_name
            FROM ai_report r
            LEFT JOIN game g ON g.id = r.game_id
            ORDER BY r.create_time DESC
            """)
    List<AiReport> selectWithGameName();
}
