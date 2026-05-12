package com.projectflow.manager.service;

import com.projectflow.manager.entity.Notification;
import java.util.List;

public interface NotificationService {
    void sendNotification(String email, String message);
    List<Notification> getMyNotifications(String email);
    void markAsRead(Long id, String email);
    long getUnreadCount(String email);
}
