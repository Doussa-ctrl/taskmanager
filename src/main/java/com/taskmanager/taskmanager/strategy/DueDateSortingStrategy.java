package com.taskmanager.taskmanager.strategy;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.model.Task;

@Component
public class DueDateSortingStrategy implements TaskSortingStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(
                    Task::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .toList();
    }
}