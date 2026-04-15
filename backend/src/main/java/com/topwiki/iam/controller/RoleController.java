package com.topwiki.iam.controller;

import com.topwiki.iam.model.dto.request.CreateRoleRequest;
import com.topwiki.iam.model.dto.request.UpdateRoleRequest;
import com.topwiki.iam.model.dto.response.ApiResponse;
import com.topwiki.iam.model.entity.Role;
import com.topwiki.iam.service.RoleService;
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

@Tag(name = "Role Management", description = "Role management APIs")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Get roles with pagination and search")
    @GetMapping
    public ApiResponse<Page<Role>> getRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name) {
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        Page<Role> roles = roleService.getRoles(pageable, code, name);
        return ApiResponse.success(roles);
    }

    @Operation(summary = "Get all roles (no pagination)")
    @GetMapping("/all")
    public ApiResponse<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ApiResponse.success(roles);
    }

    @Operation(summary = "Get role by ID")
    @GetMapping("/{id}")
    public ApiResponse<Role> getRoleById(@PathVariable String id) {
        Role role = roleService.getRoleById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        return ApiResponse.success(role);
    }

    @Operation(summary = "Create a new role")
    @PostMapping
    public ApiResponse<Role> createRole(@Valid @RequestBody CreateRoleRequest request) {
        Role role = roleService.createRole(request);
        return ApiResponse.success(role);
    }

    @Operation(summary = "Update role by ID")
    @PutMapping("/{id}")
    public ApiResponse<Role> updateRole(@PathVariable String id, @Valid @RequestBody UpdateRoleRequest request) {
        Role role = roleService.updateRole(id, request);
        return ApiResponse.success(role);
    }

    @Operation(summary = "Delete role by ID")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteRole(@PathVariable String id) {
        roleService.deleteRole(id);
        return ApiResponse.success("Role deleted successfully");
    }
}
