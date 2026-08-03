package com.gamemonitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamemonitor.common.BusinessException;
import com.gamemonitor.dto.AnalyzeRequest;
import com.gamemonitor.entity.AiReport;
import com.gamemonitor.entity.Game;
import com.gamemonitor.entity.GameData;
import com.gamemonitor.mapper.GameDataMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * AI 运营分析服务
 * 流程: 前端提交运营数据 -> 接收请求 -> 调用 AI 模型接口 -> 返回分析结果
 * 未配置 AI 接口时自动降级为内置规则分析引擎
 */
@Service
public class AiAnalyzeService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalyzeService.class);

    @Autowired
    private GameDataMapper gameDataMapper;

    @Autowired
    private GameService gameService;

    @Autowired
    private AiReportService aiReportService;

    @Value("${ai.api-url:}")
    private String aiApiUrl;

    @Value("${ai.api-key:}")
    private String aiApiKey;

    @Value("${ai.model:gpt-3.5-turbo}")
    private String aiModel;

    @Value("${ai.timeout-seconds:30}")
    private int timeoutSeconds;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成运营分析报告并保存
     */
    public AiReport analyze(AnalyzeRequest request) {
        Game game = gameService.getById(request.getGameId());
        if (game == null) {
            throw new BusinessException(404, "游戏不存在");
        }
        // 1. 查询该游戏在时间范围内的运营数据
        List<GameData> dataList = gameDataMapper.selectList(new LambdaQueryWrapper<GameData>()
                .eq(GameData::getGameId, request.getGameId())
                .ge(request.getStartDate() != null, GameData::getDate, request.getStartDate())
                .le(request.getEndDate() != null, GameData::getDate, request.getEndDate())
                .orderByAsc(GameData::getDate));
        if (dataList.isEmpty()) {
            throw new BusinessException("所选时间范围内暂无运营数据, 请调整范围");
        }

        // 2. 统计摘要
        String summary = buildSummary(game, dataList);

        // 3. 生成报告(优先调用 AI 接口, 失败则降级规则引擎)
        String content = callAiApi(summary);
        if (content == null) {
            content = ruleEngineReport(game, dataList);
        }

        // 4. 保存报告
        AiReport report = new AiReport();
        report.setGameId(game.getId());
        report.setContent(content);
        report.setGameName(game.getName());
        aiReportService.save(report);
        return report;
    }

    /**
     * 构造统计摘要(输入数据)
     */
    private String buildSummary(Game game, List<GameData> dataList) {
        GameData first = dataList.get(0);
        GameData last = dataList.get(dataList.size() - 1);
        long newUserTotal = dataList.stream().mapToLong(GameData::getNewUserCount).sum();
        long activeAvg = Math.round(dataList.stream().mapToLong(GameData::getActiveUserCount).average().orElse(0));
        BigDecimal incomeTotal = dataList.stream().map(GameData::getIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return String.format("""
                游戏名称: %s
                统计周期: %s 至 %s (共 %d 天)
                用户数量: 期初 %d, 期末 %d
                新增用户: 期内累计 %d
                活跃人数: 日均 %d
                总收入: %.2f
                首日收入: %.2f
                末日收入: %.2f
                """,
                game.getName(), first.getDate(), last.getDate(), dataList.size(),
                first.getUserCount(), last.getUserCount(),
                newUserTotal, activeAvg, incomeTotal,
                first.getIncome(), last.getIncome());
    }

    /**
     * 调用 AI 模型接口(OpenAI 兼容格式), 失败返回 null
     */
    private String callAiApi(String summary) {
        if (aiApiUrl == null || aiApiUrl.isBlank()) {
            return null;
        }
        String prompt = "你是一位资深的游戏运营分析师。请根据以下运营数据, 生成一份中文运营分析报告," +
                "报告需包含三部分: 一、当前运营情况分析; 二、数据变化趋势; 三、运营优化建议。\n\n" + summary;
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "model", aiModel,
                    "temperature", 0.7,
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是专业的游戏运营分析师"),
                            Map.of("role", "user", "content", prompt))));
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(aiApiUrl))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload, java.nio.charset.StandardCharsets.UTF_8));
            if (aiApiKey != null && !aiApiKey.isBlank()) {
                builder.header("Authorization", "Bearer " + aiApiKey);
            }
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("AI 接口调用失败, status={}, body={}", response.statusCode(), response.body());
                return null;
            }
            JsonNode root = objectMapper.readTree(response.body());
            return root.path("choices").get(0).path("message").path("content").asText(null);
        } catch (Exception e) {
            log.warn("AI 接口调用异常, 降级为规则引擎: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 内置规则分析引擎(离线可用)
     */
    private String ruleEngineReport(Game game, List<GameData> dataList) {
        GameData first = dataList.get(0);
        GameData last = dataList.get(dataList.size() - 1);
        long newUserTotal = dataList.stream().mapToLong(GameData::getNewUserCount).sum();
        long activeAvg = Math.round(dataList.stream().mapToLong(GameData::getActiveUserCount).average().orElse(0));
        BigDecimal incomeTotal = dataList.stream().map(GameData::getIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double userGrowth = growthRate(first.getUserCount(), last.getUserCount());
        double incomeGrowth = growthRate(first.getIncome().doubleValue(), last.getIncome().doubleValue());
        double newUserAvg = newUserTotal / (double) dataList.size();
        double activeRatio = activeAvg * 100.0 / Math.max(last.getUserCount(), 1);

        StringBuilder sb = new StringBuilder();
        sb.append("## 运营分析报告\n");
        sb.append("> 报告由 GameMonitor 内置规则引擎生成（未配置 AI 接口时的降级方案）\n\n");

        sb.append("### 一、当前运营情况分析\n");
        sb.append(String.format("- 统计周期: %s 至 %s，共 %d 天。\n", first.getDate(), last.getDate(), dataList.size()));
        sb.append(String.format("- 「%s」期末用户数量达 **%,d** 人，期内累计新增用户 **%,d** 人。\n",
                game.getName(), last.getUserCount(), newUserTotal));
        sb.append(String.format("- 日均活跃人数 **%,d** 人，活跃率约 **%.1f%%**，整体活跃水平%s。\n",
                activeAvg, activeRatio, activeRatio >= 15 ? "良好" : "一般"));
        sb.append(String.format("- 期内总收入 **%,.2f** 元。\n", incomeTotal));

        sb.append("### 二、数据变化趋势\n");
        sb.append(String.format("- 用户数量趋势: 周期内从 %,d 增长至 %,d，环比 **%+.1f%%**。\n",
                first.getUserCount(), last.getUserCount(), userGrowth));
        sb.append(String.format("- 收入趋势: 从 %,.2f 元 变化至 %,.2f 元，环比 **%+.1f%%**。\n",
                first.getIncome(), last.getIncome(), incomeGrowth));
        sb.append(String.format("- 新增用户: 日均新增约 **%,.0f** 人，%s。\n",
                newUserAvg, newUserAvg > 2000 ? "拉新能力较强" : "拉新仍有提升空间"));

        sb.append("### 三、运营优化建议\n");
        if (userGrowth >= 0 && incomeGrowth >= 0) {
            sb.append("1. 用户与收入保持双增长，建议维持现有运营节奏，并加大头部付费活动投放。\n");
            sb.append("2. 关注新增用户的次日留存与七日留存，优化新手引导，提升转化。\n");
            sb.append("3. 针对活跃率偏低时段（工作日）设计日常任务与签到激励，提升活跃基数。\n");
        } else if (incomeGrowth < 0) {
            sb.append("1. 收入出现下滑，建议排查付费活动效果与价格策略，及时调整礼包内容。\n");
            sb.append("2. 结合用户活跃分布，在活跃高峰前投放限时折扣，刺激付费转化。\n");
            sb.append("3. 对高价值用户建立分层运营，提供专属客服与定制福利。\n");
        } else {
            sb.append("1. 用户规模增长放缓，建议通过渠道投放与老带新活动扩大获客。\n");
            sb.append("2. 提升内容更新频率，以新版本、新玩法驱动用户回访。\n");
            sb.append("3. 建立流失预警模型，对连续多日未登录用户推送召回奖励。\n");
        }
        return sb.toString();
    }

    private double growthRate(double from, double to) {
        if (from == 0) {
            return 0;
        }
        return (to - from) / from * 100;
    }
}
