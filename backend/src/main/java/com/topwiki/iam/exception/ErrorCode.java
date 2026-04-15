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
    TOKEN_BLACKLISTED(1008, "Token has been revoked"),
    
    // User: 1101-1199
    USER_NOT_FOUND(1101, "User not found"),
    USERNAME_ALREADY_EXISTS(1102, "Username already exists"),
    EMAIL_ALREADY_EXISTS(1103, "Email already exists"),
    
    // Role: 1201-1299
    ROLE_NOT_FOUND(1201, "Role not found"),
    ROLE_CODE_ALREADY_EXISTS(1202, "Role code already exists"),
    CANNOT_DELETE_SYSTEM_ROLE(1203, "Cannot delete system role"),
    
    // Permission: 1301-1399
    PERMISSION_NOT_FOUND(1301, "Permission not found"),
    PERMISSION_CODE_ALREADY_EXISTS(1302, "Permission code already exists"),
    PERMISSION_HAS_CHILDREN(1303, "Permission has children, cannot delete"),
    
    // Project: 1401-1499
    PROJECT_NOT_FOUND(1401, "Project not found"),
    PROJECT_CODE_ALREADY_EXISTS(1402, "Project code already exists");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
