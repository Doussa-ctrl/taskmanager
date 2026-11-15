package com.taskmanager.taskmanager.factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.model.User;

@Component("GITHUB")
public class GithubUserCreator extends UserCreator {

    @Override
    public String getProvider() {
        return "GITHUB";
    }

    @Override
    public UserInfo extractInfo(Map<String, Object> a) {
        String login = (String) a.get("login");
        String name = (String) a.get("name");
        String email = (String) a.get("email");

        if (name == null || name.isBlank()) {
            name = login;
        }
        if (email == null || email.isBlank()) {
            email = login + "@users.noreply.github.com";
        }
        return new UserInfo(name, email, (String) a.get("avatar_url"));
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