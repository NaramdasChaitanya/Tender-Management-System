package com.hit.service;

import com.hit.dao.AwardDao;
import com.hit.dao.BidDao;
import com.hit.dao.TenderDao;
import com.hit.model.*;
import com.hit.util.Statuses;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Score bids against criteria + compare bids (two Evaluator use cases). */
public class EvaluationService {
    private final BidDao bids = new BidDao();
    private final TenderDao tenders = new TenderDao();
    private final AwardDao awards = new AwardDao();

    public void score(long bidId, long criterionId, long evaluatorId, BigDecimal score, String comment) {
        if (score == null) throw new ValidationException("Enter a score.");
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ValidationException("Score must be between 0 and 100.");
        }
        BidScore s = new BidScore();
        s.setBidId(bidId);
        s.setCriterionId(criterionId);
        s.setEvaluatorId(evaluatorId);
        s.setScore(score);
        s.setComment(comment);
        bids.upsertScore(s);
        Bid bid = bids.findById(bidId, true);
        BigDecimal weighted = weightedFor(bid);
        bids.saveEvaluation(bidId, weighted, false);
    }

    public BigDecimal weightedFor(Bid bid) {
        return ScoringCalculator.weightedScore(tenders.listEvaluation(bid.getTenderId()), bid.getScores());
    }

    public List<Bid> ranked(long tenderId) {
        List<EvaluationCriterion> criteria = tenders.listEvaluation(tenderId);
        List<Bid> list = new ArrayList<>();
        for (Bid b : bids.activeByTender(tenderId)) {
            if (Statuses.Bid.DISQUALIFIED.equals(b.getStatus())
                    || Statuses.Bid.WITHDRAWN.equals(b.getStatus())) continue;
            Bid full = bids.findById(b.getId(), true);
            if (full == null) continue;
            full.setWeightedScore(ScoringCalculator.weightedScore(criteria, full.getScores()));
            list.add(full);
        }
        list.sort((x, y) -> {
            BigDecimal a = x.getWeightedScore() == null ? BigDecimal.ZERO : x.getWeightedScore();
            BigDecimal b = y.getWeightedScore() == null ? BigDecimal.ZERO : y.getWeightedScore();
            int cmp = b.compareTo(a);
            if (cmp != 0) return cmp;
            BigDecimal ax = x.getSealedAmount() == null ? BigDecimal.ZERO : x.getSealedAmount();
            BigDecimal bx = y.getSealedAmount() == null ? BigDecimal.ZERO : y.getSealedAmount();
            return ax.compareTo(bx);
        });
        return list;
    }

    public long scoredCount(long evaluatorId) {
        return com.hit.util.Db.count("select count(*) from bid_scores where evaluator_id=?", evaluatorId);
    }

    public List<ComparisonEntry> comparison(long tenderId) { return awards.listComparison(tenderId); }

    public List<Bid> evaluationBoard(long tenderId, boolean revealAmounts) {
        List<EvaluationCriterion> criteria = tenders.listEvaluation(tenderId);
        List<Bid> list = bids.listByTender(tenderId, revealAmounts);
        for (Bid b : list) {
            b.setWeightedScore(ScoringCalculator.weightedScore(criteria, b.getScores()));
        }
        return list;
    }

    public void persistEvaluations(long tenderId, long actorId) {
        List<Bid> ranked = ranked(tenderId);
        int rank = 0;
        for (Bid b : ranked) {
            rank++;
            bids.saveEvaluation(b.getId(), b.getWeightedScore(), rank == 1);
        }
        List<ComparisonEntry> entries = new ArrayList<>();
        rank = 0;
        for (Bid b : ranked) {
            rank++;
            ComparisonEntry e = new ComparisonEntry();
            e.setRank(rank);
            e.setBidId(b.getId());
            e.setAmountVisible(b.getSealedAmount());
            e.setWeightedScore(b.getWeightedScore());
            e.setFinalScore(b.getWeightedScore());
            entries.add(e);
        }
        awards.replaceComparison(tenderId, actorId, entries);
    }
}