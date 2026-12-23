
package com.advocateapp.identity.controller;

import com.advocateapp.identity.entity.User;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ProtectedController {

    @GetMapping("/protected")
    public ResponseEntity<Map<String, Object>> getProtectedData(
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("message", "JWT authentication successful");
        response.put("userId", user.getId());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole().name());

        return ResponseEntity.ok(response);
    }
}
