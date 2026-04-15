package com.topwiki.iam.service.impl;

import com.topwiki.iam.exception.BusinessException;
import com.topwiki.iam.exception.ErrorCode;
import com.topwiki.iam.model.dto.request.CreatePermissionRequest;
import com.topwiki.iam.model.dto.request.UpdatePermissionRequest;
import com.topwiki.iam.model.entity.Permission;
import com.topwiki.iam.repository.PermissionRepository;
import com.topwiki.iam.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Permission> getPermissions(Pageable pageable, String code, String name) {
        Query query = new Query();
        if (code != null && !code.isEmpty()) {
            query.addCriteria(Criteria.where("code").regex(code, "i"));
        }
        if (name != null && !name.isEmpty()) {
            query.addCriteria(Criteria.where("name").regex(name, "i"));
        }
        
        // 计算总数
        long count = mongoTemplate.count(query, Permission.class);
        
        // 应用分页
        query.with(pageable);
        
        // 执行查询
        List<Permission> permissions = mongoTemplate.find(query, Permission.class);
        
        // 构建分页结果
        return new org.springframework.data.domain.PageImpl<>(permissions, pageable, count);
    }

    @Override
    public Optional<Permission> getPermissionById(String id) {
        return permissionRepository.findById(id);
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public List<Permission> getPermissionTree() {
        List<Permission> allPermissions = permissionRepository.findAll();
        Map<String, Permission> permissionMap = new HashMap<>();
        List<Permission> rootPermissions = new ArrayList<>();

        // 构建权限映射
        for (Permission permission : allPermissions) {
            permissionMap.put(permission.getId(), permission);
            // 初始化子权限列表
            permission.setChildrenIds(new ArrayList<>());
        }

        // 构建权限树
        for (Permission permission : allPermissions) {
            if (permission.getParentId() == null || permission.getParentId().isEmpty()) {
                // 根权限
                rootPermissions.add(permission);
            } else {
                // 子权限，添加到父权限的子列表中
                Permission parent = permissionMap.get(permission.getParentId());
                if (parent != null) {
                    parent.getChildrenIds().add(permission.getId());
                }
            }
        }

        return rootPermissions;
    }

    @Override
    public Permission createPermission(CreatePermissionRequest request) {
        // 检查权限代码是否已存在
        if (permissionRepository.existsByCode(request.getCode())) {
            throw new BusinessException(ErrorCode.PERMISSION_CODE_ALREADY_EXISTS);
        }

        Permission permission = new Permission();
        permission.setCode(request.getCode());
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setParentId(request.getParentId());
        permission.setLevel(request.getLevel());
        permission.setPath(request.getPath());
        permission.setComponent(request.getComponent());
        permission.setIcon(request.getIcon());
        permission.setHidden(request.isHidden());
        permission.setSort(request.getSort());
        permission.setChildrenIds(request.getChildrenIds());
        permission.setCreatedAt(Instant.now());
        permission.setUpdatedAt(Instant.now());

        return permissionRepository.save(permission);
    }

    @Override
    public Permission updatePermission(String id, UpdatePermissionRequest request) {
        Permission permission = permissionRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PERMISSION_NOT_FOUND));

        if (request.getName() != null) {
            permission.setName(request.getName());
        }

        if (request.getDescription() != null) {
            permission.setDescription(request.getDescription());
        }

        if (request.getParentId() != null) {
            permission.setParentId(request.getParentId());
        }

        if (request.getLevel() > 0) {
            permission.setLevel(request.getLevel());
        }

        if (request.getPath() != null) {
            permission.setPath(request.getPath());
        }

        if (request.getComponent() != null) {
            permission.setComponent(request.getComponent());
        }

        if (request.getIcon() != null) {
            permission.setIcon(request.getIcon());
        }

        if (request.getHidden() != null) {
            permission.setHidden(request.getHidden());
        }

        if (request.getSort() > 0) {
            permission.setSort(request.getSort());
        }

        if (request.getChildrenIds() != null) {
            permission.setChildrenIds(request.getChildrenIds());
        }

        permission.setUpdatedAt(Instant.now());
        return permissionRepository.save(permission);
    }

    @Override
    public void deletePermission(String id) {
        Permission permission = permissionRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PERMISSION_NOT_FOUND));
            
            // 检查是否有子权限
            List<Permission> children = permissionRepository.findByParentId(id);
            if (!children.isEmpty()) {
                throw new BusinessException(ErrorCode.PERMISSION_HAS_CHILDREN);
            }
            
            permissionRepository.delete(permission);
    }
}
