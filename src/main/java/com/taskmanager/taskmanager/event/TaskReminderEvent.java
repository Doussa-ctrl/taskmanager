
package com.taskmanager.taskmanager.event;

import com.taskmanager.taskmanager.enums.NotificationType;
import com.taskmanager.taskmanager.model.Task;
import com.taskmanager.taskmanager.model.User;

public class TaskReminderEvent {

    private final String title;
    private final String message;
    private final NotificationType type;
    private final User user;
    private final Task task;

    public TaskReminderEvent(
            String title,
            String message,
            NotificationType type,
            User user,
            Task task) {

        this.title = title;
        this.message = message;
        this.type = type;
        this.user = user;
        this.task = task;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public NotificationType getType() {
        return type;
    }

    public User getUser() {
        return user;
    }

    public Task getTask() {
        return task;
    }
}
