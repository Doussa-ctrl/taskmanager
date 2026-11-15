package com.taskmanager.taskmanager.factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.model.User;

@Component("GOOGLE")
public class GoogleUserCreator extends UserCreator {

    @Override
    public String getProvider() {
        return "GOOGLE";
    }

    @Override
    public UserInfo extractInfo(Map<String, Object> a) {
        return new UserInfo(
                (String) a.get("name"),
                (String) a.get("email"),
                (String) a.get("picture"));
    }

    @Override
    protected User createUser(UserInfo info) {
        User user = new User();
        user.setName(info.name());
        user.setEmail(info.email());
        user.setPicture(info.picture());
        return user;
    }
}