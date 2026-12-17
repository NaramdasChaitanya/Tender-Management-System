package com.hit.dao;

import com.hit.model.DeadlineJob;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.sql.Timestamp;
import java.util.List;

public class JobDao {
    public long create(long tenderId, String type, Timestamp dueAt) {
        return Db.insert("insert into deadline_jobs(tender_id,job_type,due_at,status) values(?,?,?,?)",
                tenderId, type, dueAt, "PENDING");
    }

    public List<DeadlineJob> due() {
        return Db.list("select j.*, t.ref_no, t.title from deadline_jobs j join tenders t on t.id=j.tender_id "
                + "where j.status='PENDING' and j.due_at<=now() order by j.due_at", this::map);
    }

    public List<DeadlineJob> listAll() {
        return Db.list("select j.*, t.ref_no, t.title from deadline_jobs j join tenders t on t.id=j.tender_id "
                + "order by j.due_at desc", this::map);
    }

    public DeadlineJob findPendingForTender(long tenderId) {
        return Db.one("select j.*, t.ref_no, t.title from deadline_jobs j join tenders t on t.id=j.tender_id "
                + "where j.tender_id=? and j.status='PENDING' order by j.id desc limit 1", this::map, tenderId);
    }

    public void markExecuted(long id) {
        Db.update("update deadline_jobs set status='EXECUTED', executed_at=now() where id=?", id);
    }

    public void cancelForTender(long tenderId) {
        Db.update("update deadline_jobs set status='CANCELLED' where tender_id=? and status='PENDING'", tenderId);
    }

    private DeadlineJob map(java.sql.ResultSet rs) throws java.sql.SQLException {
        DeadlineJob j = new DeadlineJob();
        j.setId(rs.getLong("id"));
        j.setTenderId(rs.getLong("tender_id"));
        j.setTenderRef(rs.getString("ref_no"));
        j.setTenderTitle(rs.getString("title"));
        j.setJobType(rs.getString("job_type"));
        j.setDueAt(Dates.fmt(rs.getTimestamp("due_at")));
        j.setExecutedAt(Dates.fmt(rs.getTimestamp("executed_at")));
        j.setStatus(rs.getString("status"));
        return j;
    }
}