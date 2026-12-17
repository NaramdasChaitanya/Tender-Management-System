package com.hit.dao;

import com.hit.model.Notice;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.util.List;

public class NoticeDao {
    public List<Notice> list() {
        return Db.list("select n.*, u.full_name from notices n join users u on u.id=n.created_by "
                + "order by n.created_at desc", this::map);
    }

    public Notice find(long id) {
        return Db.one("select n.*, u.full_name from notices n join users u on u.id=n.created_by where n.id=?", this::map, id);
    }

    public long create(String title, String info, long userId) {
        return Db.insert("insert into notices(title,info,created_by) values(?,?,?)", title, info, userId);
    }

    public void update(long id, String title, String info) {
        Db.update("update notices set title=?, info=?, updated_at=now() where id=?", title, info, id);
    }

    public void delete(long id) { Db.update("delete from notices where id=?", id); }

    private Notice map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Notice n = new Notice();
        n.setId(rs.getLong("id"));
        n.setTitle(rs.getString("title"));
        n.setInfo(rs.getString("info"));
        n.setCreatedByName(rs.getString("full_name"));
        n.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
        return n;
    }
}