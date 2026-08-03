package com.gamemonitor.service;

import com.gamemonitor.entity.AiReport;
import com.gamemonitor.mapper.AiReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 报告服务
 */
@Service
public class AiReportService {

    @Autowired
    private AiReportMapper aiReportMapper;

    public AiReport save(AiReport report) {
        aiReportMapper.insert(report);
        return report;
    }

    public List<AiReport> listAll() {
        return aiReportMapper.selectWithGameName();
    }

    public void delete(Long id) {
        aiReportMapper.deleteById(id);
    }
}
