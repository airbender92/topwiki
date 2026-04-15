package com.topwiki.iam.controller;

import com.topwiki.iam.model.dto.request.CreatePermissionRequest;
import com.topwiki.iam.model.dto.request.UpdatePermissionRequest;
import com.topwiki.iam.model.dto.response.ApiResponse;
import com.topwiki.iam.model.entity.Permission;
import com.topwiki.iam.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Permission Management", description = "Permission and menu management APIs")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "Get permissions with pagination and search")
    @GetMapping
    public ApiResponse<Page<Permission>> getPermissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name) {
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        Page<Permission> permissions = permissionService.getPermissions(pageable, code, name);
        return ApiResponse.success(permissions);
    }

    @Operation(summary = "Get all permissions (no pagination)")
    @GetMapping("/all")
    public ApiResponse<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return ApiResponse.success(permissions);
    }

    @Operation(summary = "Get permission tree")
    @GetMapping("/tree")
    public ApiResponse<List<Permission>> getPermissionTree() {
        List<Permission> permissionTree = permissionService.getPermissionTree();
        return ApiResponse.success(permissionTree);
    }

    @Operation(summary = "Get permission by ID")
    @GetMapping("/{id}")
    public ApiResponse<Permission> getPermissionById(@PathVariable String id) {
        Permission permission = permissionService.getPermissionById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));
        return ApiResponse.success(permission);
    }

    @Operation(summary = "Create a new permission")
    @PostMapping
    public ApiResponse<Permission> createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        Permission permission = permissionService.createPermission(request);
        return ApiResponse.success(permission);
    }

    @Operation(summary = "Update permission by ID")
    @PutMapping("/{id}")
    public ApiResponse<Permission> updatePermission(@PathVariable String id, @Valid @RequestBody UpdatePermissionRequest request) {
        Permission permission = permissionService.updatePermission(id, request);
        return ApiResponse.success(permission);
    }

    @Operation(summary = "Delete permission by ID")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePermission(@PathVariable String id) {
        permissionService.deletePermission(id);
        return ApiResponse.success("Permission deleted successfully");
    }
}
