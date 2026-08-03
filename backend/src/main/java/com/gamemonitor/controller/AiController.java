package com.gamemonitor.controller;

import com.gamemonitor.common.Result;
import com.gamemonitor.dto.AnalyzeRequest;
import com.gamemonitor.entity.AiReport;
import com.gamemonitor.service.AiAnalyzeService;
import com.gamemonitor.service.AiReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 运营分析接口
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiAnalyzeService aiAnalyzeService;

    @Autowired
    private AiReportService aiReportService;

    /**
     * 生成运营分析报告
     */
    @PostMapping("/analyze")
    public Result<AiReport> analyze(@Valid @RequestBody AnalyzeRequest request) {
        return Result.success(aiAnalyzeService.analyze(request));
    }

    /**
     * 历史报告列表
     */
    @GetMapping("/reports")
    public Result<List<AiReport>> reports() {
        return Result.success(aiReportService.listAll());
    }

    /**
     * 删除历史报告
     */
    @DeleteMapping("/reports/{id}")
    public Result<Void> deleteReport(@PathVariable Long id) {
        aiReportService.delete(id);
        return Result.success();
    }
}
