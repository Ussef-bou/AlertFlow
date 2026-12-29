package com.alertflow.enrichment.service;

import com.alertflow.enrichment.entity.KeywordRule;
import com.alertflow.enrichment.repository.KeywordRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KeywordScoreCalculatorImpl implements KeywordScoreCalculator {

    private final KeywordRuleRepository keywordRuleRepository;

    @Override
    public double calculate(String title, String description, UUID departmentId) {
        String text = buildSearchText(title, description);
        if (text.isBlank()) {
            return 0.0;
        }

        List<KeywordRule> rules = keywordRuleRepository.findActiveByDepartment(departmentId);
        double maxScore = 0.0;

        for (KeywordRule rule : rules) {
            String keyword = normalize(rule.getKeyword());
            if (text.contains(keyword)) {
                maxScore = Math.max(maxScore, rule.getScore().doubleValue());
            }
        }
        return Math.min(maxScore, 1.0);
    }

    private String buildSearchText(String title, String description) {
        return normalize((title == null ? "" : title) + " " + (description == null ? "" : description));
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).trim();
    }
}