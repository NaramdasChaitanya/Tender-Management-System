package com.hit.service;

import com.hit.model.BidScore;
import com.hit.model.EvaluationCriterion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoringCalculatorTest {

    private static EvaluationCriterion criterion(long id, int weight) {
        EvaluationCriterion c = new EvaluationCriterion();
        c.setId(id);
        c.setWeightPct(weight);
        c.setMaxScore(100);
        return c;
    }

    private static BidScore score(long criterionId, String value) {
        BidScore s = new BidScore();
        s.setCriterionId(criterionId);
        s.setScore(new BigDecimal(value));
        return s;
    }

    @Test
    void emptyScoresProduceZero() {
        assertEquals(new BigDecimal("0.00"),
                ScoringCalculator.weightedScore(List.of(criterion(1, 40)), List.of()));
    }

    @Test
    void weightsAreApplied() {
        // 80/100 * 40 + 50/100 * 20 = 32 + 10 = 42
        BigDecimal result = ScoringCalculator.weightedScore(
                List.of(criterion(1, 40), criterion(2, 20)),
                List.of(score(1, "80"), score(2, "50")));
        assertEquals(new BigDecimal("42.00"), result);
    }

    @Test
    void scoresFromMultipleEvaluatorsAreAveraged() {
        // (80 + 90) / 2 = 85 -> 85% of 100 = 85
        BigDecimal result = ScoringCalculator.weightedScore(
                List.of(criterion(1, 100)),
                List.of(score(1, "80"), score(1, "90")));
        assertEquals(new BigDecimal("85.00"), result);
    }

    @Test
    void missingCriterionIsSkipped() {
        // only criterion 1 scored: 100% of 50 = 50
        BigDecimal result = ScoringCalculator.weightedScore(
                List.of(criterion(1, 60), criterion(2, 40)),
                List.of(score(1, "50")));
        assertEquals(new BigDecimal("30.00"), result);
    }
}