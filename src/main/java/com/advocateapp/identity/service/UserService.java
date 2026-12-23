package com.advocateapp.identity.service;


import com.advocateapp.identity.constant.UserRole;
import com.advocateapp.identity.dto.*;
import com.advocateapp.identity.entity.User;
import com.advocateapp.identity.exception.InvalidCredentialsException;
import com.advocateapp.identity.repository.UserRepository;
import com.advocateapp.identity.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public RegisterResponse register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Hash password
        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        // Create user
        User user = new User(
                request.getFullName().trim(),
                email,
                encodedPassword,
                request.getPhoneNumber(),
                UserRole.CLIENT
        );

        // Save user in database
        User savedUser = userRepository.save(user);

        // Return response without password
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getRole().name(),
                "User registered successfully"
        );
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }



    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        // Find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        )
                );

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        // Check account status
        if (!user.isActive()) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        // Generate JWT with token version
        String accessToken = jwtService.generateToken(
                user.getEmail(),
                user.getTokenVersion()
        );

        return new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful",
                accessToken,
                jwtExpiration
        );
    }



    public UserProfileResponse updateProfile(
            Long userId,
            UpdateProfileRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        user.setFullName(request.getFullName().trim());
        user.setPhoneNumber(request.getPhoneNumber());

        User updatedUser = userRepository.save(user);

        return new UserProfileResponse(
                updatedUser.getId(),
                updatedUser.getFullName(),
                updatedUser.getEmail(),
                updatedUser.getPhoneNumber(),
                updatedUser.getRole().name(),
                updatedUser.isActive(),
                updatedUser.isEmailVerified(),
                updatedUser.getCreatedAt()
        );
    }


    public void changePassword(
            Long userId,
            ChangePasswordRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        // Verify current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword()
        )) {
            throw new InvalidCredentialsException(
                    "Current password is incorrect"
            );
        }

        // Prevent using the same password
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        // Encrypt new password
        String encodedPassword =
                passwordEncoder.encode(request.getNewPassword());

        user.setPassword(encodedPassword);

        // Invalidate all previously issued JWT tokens
        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);
    }


}
