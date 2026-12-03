
package com.taskmanager.taskmanager.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.event.TaskReminderEvent;

@Component
public class NotificationListener {

    private final NotificationService notificationService;

    public NotificationListener(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @EventListener
    public void handleTaskReminder(TaskReminderEvent event) {

        notificationService.createNotification(
            event.getTitle(),
            event.getMessage(),
            event.getType(),
            event.getUser(),
            event.getTask()
        );
    }
}
