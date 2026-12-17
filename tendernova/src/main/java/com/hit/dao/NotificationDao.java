package com.hit.dao;

import com.hit.model.Notification;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.util.List;

public class NotificationDao {
    public void add(long userId, String type, String message) {
        Db.update("insert into notifications(user_id,type,message) values(?,?,?)", userId, type, message);
    }

    public List<Notification> list(long userId, int limit) {
        return Db.list("select * from notifications where user_id=? order by created_at desc limit ?", rs -> {
            Notification n = new Notification();
            n.setId(rs.getLong("id"));
            n.setType(rs.getString("type"));
            n.setMessage(rs.getString("message"));
            n.setRead(rs.getBoolean("is_read"));
            n.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
            return n;
        }, userId, limit);
    }

    public int unread(long userId) {
        return (int) Db.count("select count(*) from notifications where user_id=? and is_read=0", userId);
    }

    public void markAllRead(long userId) {
        Db.update("update notifications set is_read=1 where user_id=?", userId);
    }
}