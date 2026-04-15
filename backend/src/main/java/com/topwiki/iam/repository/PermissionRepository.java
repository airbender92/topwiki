package com.topwiki.iam.repository;

import com.topwiki.iam.model.entity.Permission;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends MongoRepository<Permission, String> {

    Optional<Permission> findByCode(String code);

    List<Permission> findByParentId(String parentId);

    List<Permission> findByLevel(int level);

    boolean existsByCode(String code);
}
