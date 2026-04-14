package com.topwiki.iam.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // Common
    SUCCESS(200, "Success"),
    BAD_REQUEST(400, "Bad request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Resource not found"),
    INTERNAL_ERROR(500, "Internal server error"),

    // Auth: 1001-1099
    USERNAME_EXISTS(1001, "Username already exists"),
    EMAIL_EXISTS(1002, "Email already exists"),
    INVALID_CREDENTIALS(1003, "Invalid username or password"),
    ACCOUNT_LOCKED(1004, "Account is locked"),
    ACCOUNT_DISABLED(1005, "Account is disabled"),
    TOKEN_EXPIRED(1006, "Token has expired"),
    INVALID_REFRESH_TOKEN(1007, "Invalid refresh token"),
    TOKEN_BLACKLISTED(1008, "Token has been revoked");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
