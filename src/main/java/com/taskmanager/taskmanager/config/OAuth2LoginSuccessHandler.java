
package com.taskmanager.taskmanager.config;

import java.io.IOException;
import java.util.HashMap;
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
import com.taskmanager.taskmanager.service.GithubEmailService;
import com.taskmanager.taskmanager.model.Admin;
import com.taskmanager.taskmanager.model.User;

@Component
public class OAuth2LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final AdminService adminService;
    private final GithubEmailService githubEmailService;

    public OAuth2LoginSuccessHandler(
            UserService userService,
            AdminService adminService,
            GithubEmailService githubEmailService) {

        this.userService = userService;
        this.adminService = adminService;
        this.githubEmailService = githubEmailService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        String provider = token
                .getAuthorizedClientRegistrationId()
                .toUpperCase();

        Map<String, Object> attributes =
                new HashMap<>(token.getPrincipal().getAttributes());

        String email = (String) attributes.get("email");

        // GitHub: retrieve email from API if missing
        if ("GITHUB".equals(provider)
                && (email == null || email.isBlank())) {

            email = githubEmailService.getPrimaryEmail(token.getName());

            // Add the retrieved email to attributes
            attributes.put("email", email);
        }

        // Check whether this account belongs to an admin
        if (email != null && !email.isBlank()) {

            var adminOptional = adminService.findByEmail(email);

            if (adminOptional.isPresent()) {

                Admin admin = adminOptional.get();

                request.getSession().setAttribute(
                        "loggedAdmin", admin);

                response.sendRedirect("/admin/dashboard");
                return;
            }
        }

        // Create or retrieve normal user
        User user = userService.findOrCreateUser(
                provider, attributes);

        request.getSession().setAttribute("loggedUser", user);

        response.sendRedirect("/");
    }
}
