package com.hit.seed;

import com.hit.dao.*;
import com.hit.model.*;
import com.hit.service.*;
import com.hit.util.Dates;
import com.hit.util.Db;
import com.hit.util.PasswordUtil;
import com.hit.util.Statuses;
import com.hit.util.Store;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Creates demo accounts and mock procurement data on first start. */
public final class DataSeeder {
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private DataSeeder() { }

    public static void seedIfEmpty() {
        if (Db.count("select count(*) from users") > 0) return;

        UserDao users = new UserDao();
        EmpanelmentDao emps = new EmpanelmentDao();
        TenderService tenderService = new TenderService();
        TenderDao tenders = new TenderDao();
        BidDao bids = new BidDao();
        EvaluationService evaluation = new EvaluationService();
        AwardService awards = new AwardService();
        SchedulerService schedule = new SchedulerService();
        NoticeDao notices = new NoticeDao();

        long admin = admin(users, "Chaitanya Rao", "admin@tendernova.test", "Admin@123", "Procurement Head");
        long eval1 = evaluator(users, "Vishnu Prasad", "evaluator1@tendernova.test", "Eval@123", "Highways & Structures", "Engineering");
        long eval2 = evaluator(users, "Akhir Anand", "evaluator2@tendernova.test", "Eval@123", "Procurement & Finance", "Commercial");
        long scheduler = scheduler(users, "Deadline Scheduler", "scheduler@tendernova.test", "Sched@123");

        long acme = supplier(users, emps, admin, "Acme Infra Ltd", "acme@supplier.test", "Construction,Roads,Bridges,Facilities", Statuses.Empanelment.APPROVED);
        long zenith = supplier(users, emps, admin, "Zenith Builders", "zenith@supplier.test", "Construction,Bridges,Facilities", Statuses.Empanelment.APPROVED);
        long nova = supplier(users, emps, admin, "Nova Supplies", "nova@supplier.test", "Construction,Facilities", Statuses.Empanelment.PENDING);
        long orbit = supplier(users, emps, admin, "Orbit Logistics", "orbit@supplier.test", "Logistics,Facilities", Statuses.Empanelment.SUSPENDED);

        long t1 = tender(tenderService, admin, "NH-44 Highway Widening", "Construction", "Widening of a 24 km stretch including drainage and safety works.", "45,000,000", "40,000,000", "55,000,000", "Nagpur, MH", 10, Statuses.Tender.PUBLISHED);
        long t2 = tender(tenderService, admin, "City Ring Road Construction", "Construction", "Construction of an 8-lane ring road with two flyovers.", "120,000,000", "110,000,000", "140,000,000", "Pune, MH", 21, Statuses.Tender.PUBLISHED);
        long t3 = tender(tenderService, admin, "Metro Station Facade Works", "Construction", "Architectural facade and cladding for four metro stations.", "65,000,000", "60,000,000", "75,000,000", "Mumbai, MH", 4, Statuses.Tender.PUBLISHED);
        long t4 = tender(tenderService, admin, "Bridge Retrofit - Ward 7", "Bridges", "Seismic retrofit of an ageing road bridge.", "30,000,000", "25,000,000", "35,000,000", "Nashik, MH", 2, Statuses.Tender.PUBLISHED);
        long t5 = tender(tenderService, admin, "Warehouse Construction", "Construction", "Design and build of a 12,000 sqm logistics warehouse.", "18,000,000", "15,000,000", "22,000,000", "Aurangabad, MH", -3, Statuses.Tender.PUBLISHED);
        long t6 = tender(tenderService, admin, "Smart Lighting Upgrade", "Facilities", "LED retrofit and smart controls across 40 km of arterial roads.", "9,500,000", "8,000,000", "12,000,000", "Thane, MH", -6, Statuses.Tender.PUBLISHED);
        long t7 = tender(tenderService, admin, "Drainage Rehabilitation", "Construction", "Rehabilitation of storm-water drains in flood-prone wards.", "22,000,000", "18,000,000", "28,000,000", "Kolhapur, MH", -12, Statuses.Tender.PUBLISHED);
        tender(tenderService, admin, "Feasibility Consultancy", "Consultancy", "Feasibility study for a new multimodal hub.", "4,000,000", "3,000,000", "5,000,000", "Pune, MH", 30, Statuses.Tender.DRAFT);

        addTenderDoc(tenders, t1, "NH-44-BOQ.txt", "Bill of quantities for NH-44 widening.");
        addTenderDoc(tenders, t1, "NH-44-SCOPE.txt", "Scope of work and technical specification.");
        addTenderDoc(tenders, t2, "RING-ROAD-BOQ.txt", "Bill of quantities for the ring road.");
        addTenderDoc(tenders, t3, "METRO-FACADE.txt", "Facade design brief.");
        addTenderDoc(tenders, t4, "BRIDGE-RETROFIT.txt", "Structural assessment summary.");

        long b1 = bid(bids, t5, orbit, "16,750,000", 6, Statuses.Bid.SUBMITTED, false);
        long b2 = bid(bids, t5, zenith, "17,200,000", 5, Statuses.Bid.SUBMITTED, false);
        addBidDoc(bids, b1, "ORBIT-WAREHOUSE-PROPOSAL.txt", "Orbit technical proposal.");
        addBidDoc(bids, b2, "ZENITH-WAREHOUSE-PROPOSAL.txt", "Zenith technical proposal.");

        long b3 = bid(bids, t6, acme, "8,900,000", 9, Statuses.Bid.SUBMITTED, false);
        long b4 = bid(bids, t6, zenith, "9,100,000", 8, Statuses.Bid.SUBMITTED, false);
        addBidDoc(bids, b3, "ACME-LIGHTING.txt", "Acme lighting proposal.");
        addBidDoc(bids, b4, "ZENITH-LIGHTING.txt", "Zenith lighting proposal.");

        long b5 = bid(bids, t7, acme, "20,400,000", 20, Statuses.Bid.SUBMITTED, false);
        long b6 = bid(bids, t7, zenith, "21,000,000", 19, Statuses.Bid.SUBMITTED, false);
        addBidDoc(bids, b5, "ACME-DRAINAGE.txt", "Acme drainage proposal.");
        addBidDoc(bids, b6, "ZENITH-DRAINAGE.txt", "Zenith drainage proposal.");

        long b7 = bid(bids, t1, acme, "43,500,000", 1, Statuses.Bid.SUBMITTED, true);
        addBidDoc(bids, b7, "ACME-NH44.txt", "Acme sealed technical proposal.");
        long b8 = bid(bids, t3, zenith, "63,000,000", 1, Statuses.Bid.SUBMITTED, true);
        addBidDoc(bids, b8, "ZENITH-METRO.txt", "Zenith sealed technical proposal.");

        Db.update("update bids set sealed_amount=? where id=?", new BigDecimal("16500000"), b1);
        Db.update("update bids set sealed_amount=? where id=?", new BigDecimal("8900000"), b3);
        Db.update("update bids set sealed_amount=? where id=?", new BigDecimal("20200000"), b5);

        // Close the expired tenders through the real scheduler path: unseal, validate eligibility, notify.
        schedule.closeTender(t5, null, "Seed: deadline reached");
        schedule.closeTender(t6, null, "Seed: deadline reached");
        schedule.closeTender(t7, null, "Seed: deadline reached");

        List<EvaluationCriterion> criteria6 = tenders.listEvaluation(t6);
        scoreAll(evaluation, b3, criteria6, eval1, 88, 84, 90, 86);
        scoreAll(evaluation, b4, criteria6, eval1, 79, 81, 74, 88);
        scoreAll(evaluation, b3, criteria6, eval2, 85, 90, 88, 80);
        scoreAll(evaluation, b4, criteria6, eval2, 82, 78, 80, 84);

        List<EvaluationCriterion> criteria7 = tenders.listEvaluation(t7);
        scoreAll(evaluation, b5, criteria7, eval1, 92, 88, 90, 91);
        scoreAll(evaluation, b6, criteria7, eval1, 81, 79, 83, 80);
        scoreAll(evaluation, b5, criteria7, eval2, 90, 86, 89, 93);
        scoreAll(evaluation, b6, criteria7, eval2, 80, 82, 78, 84);

        evaluation.persistEvaluations(t7, admin);
        awards.award(t7, b5, admin, "Highest evaluated score with competitive pricing.");

        List<EvaluationCriterion> criteria5 = tenders.listEvaluation(t5);
        scoreAll(evaluation, b2, criteria5, eval1, 76, 80, 72, 78);
        evaluation.persistEvaluations(t5, admin);

        notices.create("Pre-bid meeting", "A pre-bid meeting for NH-44 will be held online on Friday at 11:00.", admin);
        notices.create("Empanelment window", "New supplier empanelment applications are reviewed every Monday.", admin);
    }

    private static void scoreAll(EvaluationService evaluation, long bidId, List<EvaluationCriterion> criteria,
                                 long evaluatorId, int... scores) {
        for (int i = 0; i < criteria.size() && i < scores.length; i++) {
            evaluation.score(bidId, criteria.get(i).getId(), evaluatorId,
                    BigDecimal.valueOf(scores[i]), "Seeded evaluation");
        }
    }

    private static long admin(UserDao dao, String name, String email, String password, String designation) {
        Administrator a = new Administrator();
        a.setFullName(name);
        a.setEmail(email);
        a.setPasswordHash(PasswordUtil.hash(password));
        a.setRole(Statuses.Role.ADMIN);
        a.setStatus(Statuses.User.ACTIVE);
        a.setDesignation(designation);
        long id = dao.insertUser(a);
        a.setId(id);
        dao.insertAdministrator(a);
        return id;
    }

    private static long evaluator(UserDao dao, String name, String email, String password,
                                  String expertise, String department) {
        Evaluator e = new Evaluator();
        e.setFullName(name);
        e.setEmail(email);
        e.setPasswordHash(PasswordUtil.hash(password));
        e.setRole(Statuses.Role.EVALUATOR);
        e.setStatus(Statuses.User.ACTIVE);
        e.setExpertise(expertise);
        e.setDepartment(department);
        long id = dao.insertUser(e);
        e.setId(id);
        dao.insertEvaluator(e);
        return id;
    }

    private static long scheduler(UserDao dao, String name, String email, String password) {
        SchedulerUser s = new SchedulerUser();
        s.setFullName(name);
        s.setEmail(email);
        s.setPasswordHash(PasswordUtil.hash(password));
        s.setRole(Statuses.Role.SCHEDULER);
        s.setStatus(Statuses.User.ACTIVE);
        s.setServiceName("TenderNova Deadline Service");
        long id = dao.insertUser(s);
        s.setId(id);
        dao.insertScheduler(s);
        return id;
    }

    private static long supplier(UserDao users, EmpanelmentDao emps, long reviewer, String company, String email,
                                 String categories, String empanelmentStatus) {
        Supplier s = new Supplier();
        s.setFullName(company + " Primary Contact");
        s.setEmail(email);
        s.setPasswordHash(PasswordUtil.hash("Supplier@123"));
        s.setRole(Statuses.Role.SUPPLIER);
        s.setStatus(Statuses.User.ACTIVE);
        s.setCompanyName(company);
        s.setCategories(categories);
        s.setPhone("+91 90000 00000");
        s.setAddress("Industrial Area, Maharashtra");
        s.setRegNo("REG-" + Math.abs(company.hashCode()));
        s.setTaxId("TAX-" + Math.abs(email.hashCode()));
        long id = users.insertUser(s);
        s.setId(id);
        users.insertSupplier(s);
        emps.create(id, Statuses.Empanelment.PENDING);
        if (!Statuses.Empanelment.PENDING.equals(empanelmentStatus)) {
            Empanelment e = emps.findBySupplier(id);
            emps.review(e.getId(), empanelmentStatus, reviewer,
                    Statuses.Empanelment.APPROVED.equals(empanelmentStatus) ? java.time.LocalDate.now().plusYears(1).toString() : null,
                    "Seeded empanelment review");
        }
        return id;
    }

    private static long tender(TenderService service, long admin, String title, String category, String desc,
                               String estimate, String min, String max, String location, int days,
                               String status) {
        Tender t = new Tender();
        t.setTitle(title);
        t.setCategory(category);
        t.setDescription(desc);
        t.setEstimatedValue(new BigDecimal(estimate.replace(",", "")));
        t.setMinBidValue(new BigDecimal(min.replace(",", "")));
        t.setMaxBidValue(new BigDecimal(max.replace(",", "")));
        t.setLocation(location);
        t.setEvaluationMethod("QCBS");
        t.setDeadline(LocalDateTime.now().plusDays(days).format(INPUT));
        service.create(t, admin);
        if (Statuses.Tender.PUBLISHED.equals(status)) {
            service.publish(t.getId());
        }
        return t.getId();
    }

    private static long bid(BidDao dao, long tenderId, long supplierId, String amount, int daysAgo,
                            String status, boolean sealed) {
        Bid b = new Bid();
        b.setRefNo(com.hit.util.Ids.bidRef());
        b.setTenderId(tenderId);
        b.setSupplierId(supplierId);
        b.setSealedAmount(new BigDecimal(amount.replace(",", "")));
        b.setCurrentRevision(1);
        b.setSubmissionHash(com.hit.util.HashUtil.submissionHash(tenderId, supplierId, b.getSealedAmount(), System.currentTimeMillis()));
        long id = dao.create(b);
        Db.update("update bids set status=?, is_sealed=?, submitted_at=? where id=?",
                status, sealed ? 1 : 0, Timestamp.valueOf(LocalDateTime.now().minusDays(daysAgo)), id);
        BidRevision r = new BidRevision();
        r.setBidId(id);
        r.setRevisionNo(1);
        r.setAmountValue(b.getSealedAmount());
        r.setDocHash(b.getSubmissionHash());
        dao.addRevision(r, supplierId);
        return id;
    }

    private static void addBidDoc(BidDao dao, long bidId, String name, String body) {
        try {
            String stored = "seed-" + System.nanoTime() + ".txt";
            Files.writeString(Store.root().resolve(stored), body);
            BidDocument d = new BidDocument();
            d.setBidId(bidId);
            d.setDocCode("SUPPORTING");
            d.setFileName(name);
            d.setStoredName(stored);
            d.setMimeType("text/plain");
            d.setSizeBytes(body.length());
            dao.addDocument(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addTenderDoc(TenderDao dao, long tenderId, String name, String body) {
        try {
            String stored = "seed-" + System.nanoTime() + ".txt";
            Files.writeString(Store.root().resolve(stored), body);
            TenderDocument d = new TenderDocument();
            d.setTenderId(tenderId);
            d.setFileName(name);
            d.setStoredName(stored);
            d.setMimeType("text/plain");
            d.setSizeBytes(body.length());
            d.setVersion(1);
            dao.addDocument(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}