package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.UpdateUserProfileRequestDto;
import com.GroupSix.SingleWallet.dto.UserProfileDto;
import com.GroupSix.SingleWallet.dto.VerifyPasswordRequestDto;
import com.GroupSix.SingleWallet.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/{username}/profile")
    public ResponseEntity<UserProfileDto> getProfile(@PathVariable String username, Authentication authentication) {
        UserProfileDto profile = authService.getProfile(username, authentication.getName());
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/{username}/profile")
    public ResponseEntity<UserProfileDto> updateProfile(
            @PathVariable String username,
            @RequestBody UpdateUserProfileRequestDto request,
            Authentication authentication
    ) {
        UserProfileDto profile = authService.updateProfile(username, request, authentication.getName());
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/{username}/verify-password")
    public ResponseEntity<Void> verifyPassword(
            @PathVariable String username,
            @RequestBody VerifyPasswordRequestDto request,
            Authentication authentication
    ) {
        authService.verifyCurrentPassword(username, request.getPassword(), authentication.getName());
        return ResponseEntity.noContent().build();
    }
}