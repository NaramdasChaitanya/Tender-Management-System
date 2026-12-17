package com.hit.service;

import com.hit.dao.NotificationDao;
import com.hit.model.Notification;

import java.util.List;

public class NotificationService {
    private final NotificationDao dao = new NotificationDao();

    public void notify(long userId, String type, String message) { dao.add(userId, type, message); }

    public List<Notification> forUser(long userId, int limit) { return dao.list(userId, limit); }

    public int unread(long userId) { return dao.unread(userId); }

    public void markAllRead(long userId) { dao.markAllRead(userId); }
}