
package com.advocateapp.identity.controller;

import com.advocateapp.identity.dto.ChangePasswordRequest;
import com.advocateapp.identity.dto.UpdateProfileRequest;
import com.advocateapp.identity.dto.UserProfileResponse;
import com.advocateapp.identity.entity.User;

import com.advocateapp.identity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole().name(),
                user.isActive(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }


    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication
    ) {

        User loggedInUser = (User) authentication.getPrincipal();

        UserProfileResponse response =
                userService.updateProfile(
                        loggedInUser.getId(),
                        request
                );

        return ResponseEntity.ok(response);
    }


    @PutMapping("/me/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {

        User loggedInUser = (User) authentication.getPrincipal();

        userService.changePassword(
                loggedInUser.getId(),
                request
        );

        return ResponseEntity.ok(
                "Password changed successfully"
        );
    }

}
