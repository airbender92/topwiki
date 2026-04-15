package com.topwiki.iam.service.impl;

import com.topwiki.iam.exception.BusinessException;
import com.topwiki.iam.exception.ErrorCode;
import com.topwiki.iam.model.dto.request.CreateRoleRequest;
import com.topwiki.iam.model.dto.request.UpdateRoleRequest;
import com.topwiki.iam.model.entity.Role;
import com.topwiki.iam.repository.RoleRepository;
import com.topwiki.iam.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Role> getRoles(Pageable pageable, String code, String name) {
        Query query = new Query();
        if (code != null && !code.isEmpty()) {
            query.addCriteria(Criteria.where("code").regex(code, "i"));
        }
        if (name != null && !name.isEmpty()) {
            query.addCriteria(Criteria.where("name").regex(name, "i"));
        }
        
        // 计算总数
        long count = mongoTemplate.count(query, Role.class);
        
        // 应用分页
        query.with(pageable);
        
        // 执行查询
        List<Role> roles = mongoTemplate.find(query, Role.class);
        
        // 构建分页结果
        return new org.springframework.data.domain.PageImpl<>(roles, pageable, count);
    }

    @Override
    public Optional<Role> getRoleById(String id) {
        return roleRepository.findById(id);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role createRole(CreateRoleRequest request) {
        // 检查角色代码是否已存在
        if (roleRepository.existsByCode(request.getCode())) {
            throw new BusinessException(ErrorCode.ROLE_CODE_ALREADY_EXISTS);
        }

        Role role = new Role();
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setPermissionIds(request.getPermissionIds());
        role.setSystem(request.isSystem());
        role.setCreatedAt(Instant.now());
        role.setUpdatedAt(Instant.now());

        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(String id, UpdateRoleRequest request) {
        Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));

        if (request.getName() != null) {
            role.setName(request.getName());
        }

        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }

        if (request.getPermissionIds() != null) {
            role.setPermissionIds(request.getPermissionIds());
        }

        role.setUpdatedAt(Instant.now());
        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(String id) {
        Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));
            
            // 系统角色不能删除
            if (role.isSystem()) {
                throw new BusinessException(ErrorCode.CANNOT_DELETE_SYSTEM_ROLE);
            }
            
            roleRepository.delete(role);
    }
}
