package com.topwiki.iam.controller;

import com.topwiki.iam.model.dto.request.LoginRequest;
import com.topwiki.iam.model.dto.request.RefreshTokenRequest;
import com.topwiki.iam.model.dto.request.RegisterRequest;
import com.topwiki.iam.model.dto.response.ApiResponse;
import com.topwiki.iam.model.dto.response.TokenResponse;
import com.topwiki.iam.model.dto.response.UserInfoResponse;
import com.topwiki.iam.security.SecurityUtils;
import com.topwiki.iam.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Authentication and authorization APIs")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success("Registration successful");
    }

    @Operation(summary = "Login with username and password")
    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request,
                                            HttpServletRequest httpRequest) {
        TokenResponse tokenResponse = authService.login(request, httpRequest);
        return ApiResponse.success(tokenResponse);
    }

    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse tokenResponse = authService.refresh(request);
        return ApiResponse.success(tokenResponse);
    }

    @Operation(summary = "Logout and invalidate tokens")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                    @RequestBody(required = false) RefreshTokenRequest request) {
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        String refreshToken = request != null ? request.getRefreshToken() : null;
        authService.logout(accessToken, refreshToken);
        return ApiResponse.success("Logout successful");
    }

    @Operation(summary = "Get current user info")
    @GetMapping("/me")
    public ApiResponse<UserInfoResponse> getCurrentUser() {
        String userId = SecurityUtils.getCurrentUserId();
        UserInfoResponse userInfo = authService.getCurrentUser(userId);
        return ApiResponse.success(userInfo);
    }
}
