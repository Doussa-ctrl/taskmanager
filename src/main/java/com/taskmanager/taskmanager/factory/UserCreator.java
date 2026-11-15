package com.taskmanager.taskmanager.factory;

import java.util.Map;

import com.taskmanager.taskmanager.model.User;

public abstract class UserCreator {

    public abstract String getProvider();

    public abstract UserInfo extractInfo(Map<String, Object> attributes);

    protected abstract User createUser(UserInfo info);

    public User create(UserInfo info) {
        User user = createUser(info);
        user.setProvider(getProvider());
        return user;
    }
}