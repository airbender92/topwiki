package com.topwiki.iam.service;

import com.topwiki.iam.exception.BusinessException;
import com.topwiki.iam.exception.ErrorCode;
import com.topwiki.iam.model.dto.request.LoginRequest;
import com.topwiki.iam.model.dto.request.RefreshTokenRequest;
import com.topwiki.iam.model.dto.request.RegisterRequest;
import com.topwiki.iam.model.dto.response.TokenResponse;
import com.topwiki.iam.model.dto.response.UserInfoResponse;
import com.topwiki.iam.model.entity.Role;
import com.topwiki.iam.model.entity.TokenBlacklist;
import com.topwiki.iam.model.entity.User;
import com.topwiki.iam.model.enums.UserStatus;
import com.topwiki.iam.repository.PermissionRepository;
import com.topwiki.iam.repository.RoleRepository;
import com.topwiki.iam.repository.TokenBlacklistRepository;
import com.topwiki.iam.repository.UserRepository;
import com.topwiki.iam.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_LOGIN_FAIL_COUNT = 5;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname() : request.getUsername());
        user.setStatus(UserStatus.ACTIVE);

        // Assign default USER role if exists
        roleRepository.findByCode("USER")
                .ifPresent(role -> user.getRoleIds().add(role.getId()));

        userRepository.save(user);
        log.info("User registered: {}", user.getUsername());
    }

    public TokenResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        // Check account status
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }
        if (user.getStatus() == UserStatus.DISABLED) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.setLoginFailCount(user.getLoginFailCount() + 1);
            if (user.getLoginFailCount() >= MAX_LOGIN_FAIL_COUNT) {
                user.setStatus(UserStatus.LOCKED);
                log.warn("User account locked due to too many failed attempts: {}", user.getUsername());
            }
            userRepository.save(user);
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        // Reset fail count and update login info
        user.setLoginFailCount(0);
        user.setLastLoginAt(Instant.now());
        user.setLastLoginIp(getClientIp(httpRequest));
        userRepository.save(user);

        // Get role codes
        List<String> roleCodes = getRoleCodes(user);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user, roleCodes);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        log.info("User logged in: {}", user.getUsername());
        return TokenResponse.of(accessToken, refreshToken, jwtTokenProvider.getAccessTokenExpiration());
    }

    public TokenResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // Validate refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String tokenType = jwtTokenProvider.getTokenType(refreshToken);
        if (!"REFRESH".equals(tokenType)) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        // Get user
        String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

        // Blacklist old refresh token (Rotation strategy)
        blacklistToken(refreshToken, userId, "REFRESH", "TOKEN_REFRESH");

        // Generate new token pair
        List<String> roleCodes = getRoleCodes(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(user, roleCodes);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);

        log.info("Token refreshed for user: {}", user.getUsername());
        return TokenResponse.of(newAccessToken, newRefreshToken, jwtTokenProvider.getAccessTokenExpiration());
    }

    public void logout(String accessToken, String refreshToken) {
        // Blacklist access token
        if (StringUtils.hasText(accessToken)) {
            try {
                String userId = jwtTokenProvider.getUserIdFromToken(accessToken);
                blacklistToken(accessToken, userId, "ACCESS", "LOGOUT");
            } catch (JwtException e) {
                log.debug("Failed to blacklist access token: {}", e.getMessage());
            }
        }

        // Blacklist refresh token
        if (StringUtils.hasText(refreshToken)) {
            try {
                String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
                blacklistToken(refreshToken, userId, "REFRESH", "LOGOUT");
            } catch (JwtException e) {
                log.debug("Failed to blacklist refresh token: {}", e.getMessage());
            }
        }
    }

    public UserInfoResponse getCurrentUser(String userId) {
        User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));

        List<String> roleCodes = getRoleCodes(user);
        List<String> permissions = getPermissions(user);

        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .roles(roleCodes)
                .permissions(permissions)
                .build();
    }

    private List<String> getPermissions(User user) {
        if (user.getRoleIds() == null || user.getRoleIds().isEmpty()) {
            return List.of();
        }
        // 获取用户的所有角色
        List<Role> roles = roleRepository.findByIdIn(user.getRoleIds());
        // 收集所有角色的权限ID
        List<String> permissionIds = roles.stream()
                .flatMap(role -> role.getPermissionIds() != null ? role.getPermissionIds().stream() : java.util.stream.Stream.empty())
                .distinct()
                .toList();
        // 根据权限ID获取权限代码
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return permissionRepository.findAllById(permissionIds).stream()
                .map(permission -> permission.getCode())
                .toList();
    }

    private List<String> getRoleCodes(User user) {
        if (user.getRoleIds() == null || user.getRoleIds().isEmpty()) {
            return List.of();
        }
        return roleRepository.findByIdIn(user.getRoleIds()).stream()
                .map(Role::getCode)
                .toList();
    }

    private void blacklistToken(String token, String userId, String tokenType, String reason) {
        try {
            Claims claims = jwtTokenProvider.extractAllClaims(token);
            TokenBlacklist blacklist = new TokenBlacklist();
            blacklist.setJti(claims.getId());
            blacklist.setUserId(userId);
            blacklist.setTokenType(tokenType);
            blacklist.setReason(reason);
            blacklist.setExpireAt(claims.getExpiration().toInstant());
            tokenBlacklistRepository.save(blacklist);
        } catch (JwtException e) {
            log.debug("Cannot blacklist token: {}", e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // Take first IP if multiple
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
