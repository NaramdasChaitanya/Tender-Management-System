package com.hit.dao;

import com.hit.model.AuditLog;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.util.List;

public class AuditDao {
    public void log(Long actorId, String action, String entityType, String entityId, String details, String ip) {
        Db.update("insert into audit_logs(actor_id,action,entity_type,entity_id,details,ip) values(?,?,?,?,?,?)",
                actorId, action, entityType, entityId, details, ip);
    }

    public List<AuditLog> recent(int limit) {
        return Db.list("select a.*, u.full_name from audit_logs a left join users u on u.id=a.actor_id "
                + "order by a.created_at desc limit ?", rs -> {
            AuditLog a = new AuditLog();
            a.setId(rs.getLong("id"));
            a.setActorName(rs.getString("full_name"));
            a.setAction(rs.getString("action"));
            a.setEntityType(rs.getString("entity_type"));
            a.setEntityId(rs.getString("entity_id"));
            a.setDetails(rs.getString("details"));
            a.setIp(rs.getString("ip"));
            a.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
            return a;
        }, limit);
    }
}