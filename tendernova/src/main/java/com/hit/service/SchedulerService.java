package com.hit.service;

import com.hit.dao.BidDao;
import com.hit.dao.JobDao;
import com.hit.dao.TenderDao;
import com.hit.dao.UserDao;
import com.hit.model.*;
import com.hit.util.Config;
import com.hit.util.Statuses;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Secondary actor: closes tenders when their deadline is reached. */
public class SchedulerService {
    private final TenderDao tenders = new TenderDao();
    private final BidDao bids = new BidDao();
    private final JobDao jobs = new JobDao();
    private final UserDao users = new UserDao();
    private final EligibilityService eligibility = new EligibilityService();
    private final NotificationService notifications = new NotificationService();
    private final AuditService audit = new AuditService();

    private ScheduledExecutorService executor;

    public void start() {
        int seconds = Config.getInt("app.scheduler.seconds", 30);
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "tendernova-scheduler");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleWithFixedDelay(() -> {
            try { runDueJobs(); } catch (Exception e) { e.printStackTrace(); }
        }, 5, seconds, TimeUnit.SECONDS);
    }

    public void stop() {
        if (executor != null) executor.shutdownNow();
    }

    public int runDueJobs() {
        int closed = 0;
        for (DeadlineJob job : jobs.due()) {
            if (closeTender(job.getTenderId(), null, "Deadline reached")) closed++;
            jobs.markExecuted(job.getId());
        }
        for (Tender t : tenders.dueForClosing()) {
            if (closeTender(t.getId(), null, "Deadline reached (sweep)")) closed++;
        }
        return closed;
    }

    public boolean closeTender(long tenderId, Long actorId, String reason) {
        Tender tender = tenders.findById(tenderId);
        if (tender == null) return false;
        if (!Statuses.Tender.PUBLISHED.equals(tender.getStatus())
                && !Statuses.Tender.CLOSED.equals(tender.getStatus())) return false;

        tenders.close(tenderId);
        bids.unsealForTender(tenderId);

        List<Bid> active = bids.activeByTender(tenderId);
        for (Bid b : active) {
            Bid full = bids.findById(b.getId(), true);
            User u = users.findById(b.getSupplierId());
            Supplier supplier = u instanceof Supplier ? (Supplier) u : null;
            boolean ok = full != null && eligibility.runAndSave(full, tender, supplier);
            if (!ok) bids.setStatus(b.getId(), Statuses.Bid.DISQUALIFIED);
            notifications.notify(b.getSupplierId(), "TENDER_CLOSED",
                    "Tender " + tender.getRefNo() + " closed. Your bid is " + (ok ? "eligible" : "disqualified") + ".");
        }

        tenders.setStatus(tenderId, Statuses.Tender.UNDER_EVALUATION);
        jobs.cancelForTender(tenderId);

        Long schedulerId = users.firstIdByRole(Statuses.Role.SCHEDULER);
        audit.log(actorId != null ? actorId : schedulerId, "TENDER_CLOSED", "tender", String.valueOf(tenderId),
                reason + " (" + active.size() + " bids unsealed)", null);
        return true;
    }

    public List<DeadlineJob> jobs() { return jobs.listAll(); }
}