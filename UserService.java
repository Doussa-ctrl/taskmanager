
package com.taskmanager.taskmanager.service;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

import com.taskmanager.taskmanager.enums.AccountStatus;
import com.taskmanager.taskmanager.factory.UserCreator;
import com.taskmanager.taskmanager.factory.UserInfo;
import com.taskmanager.taskmanager.model.User;
import com.taskmanager.taskmanager.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final Map<String, UserCreator> creators;

    public UserService(
            UserRepository userRepository,
            Map<String, UserCreator> creators) {

        this.userRepository = userRepository;
        this.creators = creators;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public User findOrCreateUser(
            String provider,
            Map<String, Object> attributes) {

        // 1. Select the appropriate Factory
        UserCreator creator = creators.get(provider);

        if (creator == null) {
            throw new IllegalArgumentException(
                "Unsupported provider: " + provider
            );
        }

        // 2. Extract user information using Factory
        UserInfo info = creator.extractInfo(attributes);

        // 3. Check if email is available
        if (info.email() == null || info.email().isBlank()) {
            throw new IllegalStateException(
                "No email available for this account."
            );
        }

        // 4. Search for existing user
        Optional<User> existing =
                userRepository.findByEmail(info.email());

        if (existing.isPresent()) {

            User user = existing.get();

            // 5. Check account status
            if (user.getAccountStatus() == AccountStatus.INACTIVE) {
                throw new DisabledException(
                    "Your account has been deactivated by admin."
                );
            }

            return user;
        }

        // 6. Create a new user using Factory
        User newUser = creator.create(info);

        return userRepository.save(newUser);
    }
}
