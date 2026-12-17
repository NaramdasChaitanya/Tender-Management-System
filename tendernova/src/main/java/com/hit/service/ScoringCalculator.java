package com.hit.service;

import com.hit.model.BidScore;
import com.hit.model.EvaluationCriterion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Pure scoring math, unit-tested without a database. */
public final class ScoringCalculator {
    private ScoringCalculator() { }

    public static BigDecimal weightedScore(List<EvaluationCriterion> criteria, List<BidScore> scores) {
        if (criteria == null || criteria.isEmpty() || scores == null || scores.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        Map<Long, List<BidScore>> byCriterion = scores.stream()
                .collect(Collectors.groupingBy(BidScore::getCriterionId));
        BigDecimal total = BigDecimal.ZERO;
        for (EvaluationCriterion c : criteria) {
            List<BidScore> given = byCriterion.get(c.getId());
            if (given == null || given.isEmpty()) continue;
            BigDecimal average = given.stream().map(BidScore::getScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(given.size()), 4, RoundingMode.HALF_UP);
            BigDecimal normalised = average.divide(BigDecimal.valueOf(c.getMaxScore()), 4, RoundingMode.HALF_UP);
            total = total.add(normalised.multiply(BigDecimal.valueOf(c.getWeightPct())));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}