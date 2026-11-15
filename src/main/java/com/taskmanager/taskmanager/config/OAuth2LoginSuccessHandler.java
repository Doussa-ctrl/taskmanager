package com.taskmanager.taskmanager.config;

import java.io.IOException;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.taskmanager.taskmanager.service.AdminService;
import com.taskmanager.taskmanager.service.UserService;
import com.taskmanager.taskmanager.model.Admin;
import com.taskmanager.taskmanager.model.User;

@Component
public class OAuth2LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final AdminService adminService;

    public OAuth2LoginSuccessHandler(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        // ← تعديل 1: قراءة اسم المزوّد ("google" ← "GOOGLE")
        String provider = token.getAuthorizedClientRegistrationId().toUpperCase();

        Map<String, Object> attributes =
                token.getPrincipal().getAttributes();

        // ← تعديل 2: حُذف سطرا name و picture، وبقي email لفحص الـ Admin
        String email = (String) attributes.get("email");

        var adminOptional = adminService.findByEmail(email);

        if (adminOptional.isPresent()) {

            Admin admin = adminOptional.get();

            request.getSession().setAttribute(
                    "loggedAdmin", admin);

            response.sendRedirect("/admin/dashboard");
        } else {
            // ← تعديل 3: تمرير المزوّد والـ attributes بدل name/email/picture
            User user = userService.findOrCreateUser(provider, attributes);

            request.getSession().setAttribute("loggedUser", user);
            response.sendRedirect("/");
        }
    }
}