package com.epam.gym.controller;

import com.epam.gym.controller.AuthHeaderParser.AuthCredentials;
import com.epam.gym.dto.request.ChangePasswordRequest;
import com.epam.gym.security.Authenticated;
import com.epam.gym.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Login and password management endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    @SecurityRequirement(name = "basicAuth")
    @Operation(summary = "User login", description = "Authenticates a trainee or trainer using HTTP Basic Authorization header")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials or inactive account"),
            @ApiResponse(responseCode = "403", description = "Access forbidden")
    })
    public ResponseEntity<Void> login(@Authenticated AuthCredentials creds) {
        authService.login(creds.username(), creds.password());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/login")
    @Operation(summary = "Change password", description = "Authenticates by username and old password from the request body, then sets the new password")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Invalid username or old password")
    })
    public ResponseEntity<Void> changeLogin(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(request.username(), request.oldPassword(), request.newPassword());
        return ResponseEntity.ok().build();
    }
}
