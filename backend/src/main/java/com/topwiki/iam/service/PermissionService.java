package com.topwiki.iam.service;

import com.topwiki.iam.model.entity.Permission;
import com.topwiki.iam.model.dto.request.CreatePermissionRequest;
import com.topwiki.iam.model.dto.request.UpdatePermissionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PermissionService {

    Page<Permission> getPermissions(Pageable pageable, String code, String name);
    
    Optional<Permission> getPermissionById(String id);
    
    List<Permission> getAllPermissions();
    
    List<Permission> getPermissionTree();
    
    Permission createPermission(CreatePermissionRequest request);
    
    Permission updatePermission(String id, UpdatePermissionRequest request);
    
    void deletePermission(String id);
}
