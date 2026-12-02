package com.taskmanager.taskmanager.strategy;


import java.util.List;

import com.taskmanager.taskmanager.model.Task;

public interface TaskSortingStrategy {

    List<Task> sort(List<Task> tasks);

}