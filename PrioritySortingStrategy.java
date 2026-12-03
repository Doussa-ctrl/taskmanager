package com.taskmanager.taskmanager.strategy;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.enums.Priority;
import com.taskmanager.taskmanager.model.Task;

@Component
public class PrioritySortingStrategy implements TaskSortingStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(task -> {
                    if (task.getPriority() == Priority.HIGH) return 1;
                    if (task.getPriority() == Priority.MEDIUM) return 2;
                    return 3;
                }))
                .toList();
    }
}