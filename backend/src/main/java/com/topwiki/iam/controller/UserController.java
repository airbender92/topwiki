package com.topwiki.iam.controller;

import com.topwiki.iam.model.dto.request.CreateUserRequest;
import com.topwiki.iam.model.dto.request.UpdateUserRequest;
import com.topwiki.iam.model.dto.response.ApiResponse;
import com.topwiki.iam.model.dto.response.UserInfoResponse;
import com.topwiki.iam.model.entity.User;
import com.topwiki.iam.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User Management", description = "User management APIs")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get users with pagination and search")
    @GetMapping
    public ApiResponse<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email) {
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        Page<User> users = userService.getUsers(pageable, username, email);
        return ApiResponse.success(users);
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public ApiResponse<User> getUserById(@PathVariable String id) {
        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.success(user);
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public ApiResponse<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.createUser(request);
        return ApiResponse.success(user);
    }

    @Operation(summary = "Update user by ID")
    @PutMapping("/{id}")
    public ApiResponse<User> updateUser(@PathVariable String id, @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.updateUser(id, request);
        return ApiResponse.success(user);
    }

    @Operation(summary = "Delete user by ID")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ApiResponse.success("User deleted successfully");
    }

    @Operation(summary = "Get user info")
    @GetMapping("/info/{id}")
    public ApiResponse<UserInfoResponse> getUserInfo(@PathVariable String id) {
        UserInfoResponse userInfo = userService.getUserInfo(id);
        return ApiResponse.success(userInfo);
    }
}
