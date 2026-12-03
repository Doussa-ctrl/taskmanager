
package com.taskmanager.taskmanager.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.event.TaskReminderEvent;
import com.taskmanager.taskmanager.model.Task;

@Component
public class EmailListener {

    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @EventListener
    public void handleTaskReminder(TaskReminderEvent event) {

        Task task = event.getTask();

        String email = task.getUser().getEmail();

        emailService.sendEmail(
            email,
            event.getTitle(),
            event.getMessage()
        );
    }
}
