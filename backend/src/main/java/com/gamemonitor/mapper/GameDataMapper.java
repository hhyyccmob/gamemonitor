package com.gamemonitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamemonitor.entity.GameData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface GameDataMapper extends BaseMapper<GameData> {

    /**
     * 按日期聚合(全平台或指定游戏)
     */
    @Select("""
            <script>
            SELECT date,
                   SUM(user_count)        AS user_count,
                   SUM(new_user_count)    AS new_user_count,
                   SUM(active_user_count) AS active_user_count,
                   SUM(income)            AS income
            FROM game_data
            WHERE 1 = 1
            <if test="gameId != null"> AND game_id = #{gameId} </if>
            <if test="start != null"> AND date &gt;= #{start} </if>
            <if test="end != null"> AND date &lt;= #{end} </if>
            GROUP BY date
            ORDER BY date
            </script>
            """)
    List<Map<String, Object>> aggregateByDate(@Param("gameId") Long gameId,
                                              @Param("start") LocalDate start,
                                              @Param("end") LocalDate end);

    /**
     * 按游戏聚合: 用户数量取最新一天累计值, 其余为区间求和
     */
    @Select("""
            <script>
            SELECT g.id   AS game_id,
                   g.name AS game_name,
                   SUM(gd.new_user_count)    AS new_user_count,
                   SUM(gd.active_user_count) AS active_user_count,
                   SUM(gd.income)            AS income,
                   MAX(gd.user_count)        AS user_count
            FROM game g
            JOIN game_data gd ON gd.game_id = g.id
            <where>
                <if test="gameId != null"> AND g.id = #{gameId} </if>
                <if test="start != null"> AND gd.date &gt;= #{start} </if>
                <if test="end != null"> AND gd.date &lt;= #{end} </if>
            </where>
            GROUP BY g.id, g.name
            ORDER BY income DESC
            </script>
            """)
    List<Map<String, Object>> aggregateByGame(@Param("gameId") Long gameId,
                                              @Param("start") LocalDate start,
                                              @Param("end") LocalDate end);
}
