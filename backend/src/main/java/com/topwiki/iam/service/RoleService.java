package com.topwiki.iam.service;

import com.topwiki.iam.model.entity.Role;
import com.topwiki.iam.model.dto.request.CreateRoleRequest;
import com.topwiki.iam.model.dto.request.UpdateRoleRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface RoleService {

    Page<Role> getRoles(Pageable pageable, String code, String name);
    
    Optional<Role> getRoleById(String id);
    
    List<Role> getAllRoles();
    
    Role createRole(CreateRoleRequest request);
    
    Role updateRole(String id, UpdateRoleRequest request);
    
    void deleteRole(String id);
}
