package com.hit.service;

import com.hit.dao.JobDao;
import com.hit.dao.TenderDao;
import com.hit.model.*;
import com.hit.util.Ids;
import com.hit.util.Statuses;
import com.hit.util.Store;

import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;

public class TenderService {
    private final TenderDao dao = new TenderDao();
    private final JobDao jobs = new JobDao();

    public Tender create(Tender t, long adminId) {
        if (t.getTitle() == null || t.getTitle().isBlank()) throw new ValidationException("Tender title is required.");
        if (t.getDeadline() == null || t.getDeadline().isBlank()) throw new ValidationException("Closing date is required.");
        if (t.getEstimatedValue() == null) t.setEstimatedValue(java.math.BigDecimal.ZERO);
        t.setRefNo(Ids.tenderRef());
        t.setCreatedBy(adminId);
        long id = dao.create(t);
        t.setId(id);
        seedCriteria(t);
        return t;
    }

    public void update(Tender t) {
        if (Statuses.Tender.AWARDED.equals(t.getStatus())) {
            throw new ValidationException("An awarded tender can no longer be edited.");
        }
        dao.update(t);
    }

    public void publish(long tenderId) {
        Tender t = dao.findById(tenderId);
        if (t == null) throw new ValidationException("Tender not found.");
        if (!Statuses.Tender.DRAFT.equals(t.getStatus())) throw new ValidationException("Only draft tenders can be published.");
        dao.publish(tenderId);
        jobs.cancelForTender(tenderId);
        jobs.create(tenderId, Statuses.Job.CLOSE_TENDER, java.sql.Timestamp.valueOf(t.getDeadlineTs().toLocalDateTime()));
    }

    public List<Tender> all(String status, String search) { return dao.listAll(status, search); }
    public List<Tender> publishedForSupplier(long supplierId, String search) { return dao.listPublishedForSupplier(supplierId, search); }
    public List<Tender> forSupplier(long supplierId) { return dao.listForSupplier(supplierId); }
    public List<Tender> underEvaluation() { return dao.underEvaluation(); }
    public Tender find(long id) { return dao.findById(id); }

    public void addDocument(long tenderId, Part part, long uploadedBy) {
        if (part == null || part.getSize() == 0) throw new ValidationException("Choose a file to upload.");
        try {
            String stored = Store.save(part, "tender-" + tenderId);
            TenderDocument d = new TenderDocument();
            d.setTenderId(tenderId);
            d.setFileName(part.getSubmittedFileName());
            d.setStoredName(stored);
            d.setMimeType(part.getContentType());
            d.setSizeBytes(part.getSize());
            d.setVersion(1);
            dao.addDocument(d);
        } catch (IOException e) {
            throw new ValidationException("Document upload failed: " + e.getMessage());
        }
    }

    public TenderDocument document(long id) { return dao.findDocument(id); }

    public List<TenderDocument> documents(long tenderId) { return dao.listDocuments(tenderId); }

    public long countAll() { return dao.countAll(); }
    public long countByStatus(String status) { return dao.countByStatus(status); }

    private void seedCriteria(Tender t) {
        EligibilityCriterion emp = new EligibilityCriterion();
        emp.setTenderId(t.getId());
        emp.setCode("EMPANELMENT");
        emp.setDescription("Supplier must hold a valid empanelment approval.");
        emp.setMandatory(true);
        dao.addEligibility(emp);

        EligibilityCriterion cat = new EligibilityCriterion();
        cat.setTenderId(t.getId());
        cat.setCode("CATEGORY");
        cat.setDescription("Supplier must be empanelled for the tender category (" + t.getCategory() + ").");
        cat.setMandatory(true);
        dao.addEligibility(cat);

        EligibilityCriterion deadline = new EligibilityCriterion();
        deadline.setTenderId(t.getId());
        deadline.setCode("DEADLINE");
        deadline.setDescription("Bid must be submitted before the tender closing time.");
        deadline.setMandatory(true);
        dao.addEligibility(deadline);

        EligibilityCriterion amount = new EligibilityCriterion();
        amount.setTenderId(t.getId());
        amount.setCode("AMOUNT_RANGE");
        amount.setDescription("Bid amount must fall within the advertised range.");
        amount.setMandatory(true);
        amount.setMinValue(t.getMinBidValue());
        amount.setMaxValue(t.getMaxBidValue());
        dao.addEligibility(amount);

        EligibilityCriterion docs = new EligibilityCriterion();
        docs.setTenderId(t.getId());
        docs.setCode("DOCUMENTS");
        docs.setDescription("At least one supporting document must be attached to the bid.");
        docs.setMandatory(true);
        dao.addEligibility(docs);

        addEvaluation(t.getId(), "TECHNICAL", "Technical quality of proposal", 40);
        addEvaluation(t.getId(), "FINANCIAL", "Competitiveness of financial offer", 30);
        addEvaluation(t.getId(), "EXPERIENCE", "Relevant past experience", 20);
        addEvaluation(t.getId(), "DELIVERY", "Delivery timeline and capacity", 10);
    }

    private void addEvaluation(long tenderId, String code, String name, int weight) {
        EvaluationCriterion c = new EvaluationCriterion();
        c.setTenderId(tenderId);
        c.setCode(code);
        c.setName(name);
        c.setWeightPct(weight);
        c.setMaxScore(100);
        dao.addEvaluation(c);
    }
}