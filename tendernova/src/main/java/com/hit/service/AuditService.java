package com.hit.service;

import com.hit.dao.AuditDao;
import com.hit.model.AuditLog;

import java.util.List;

public class AuditService {
    private final AuditDao dao = new AuditDao();

    public void log(Long actorId, String action, String entityType, String entityId, String details, String ip) {
        dao.log(actorId, action, entityType, entityId, details, ip);
    }

    public List<AuditLog> recent(int limit) { return dao.recent(limit); }
}