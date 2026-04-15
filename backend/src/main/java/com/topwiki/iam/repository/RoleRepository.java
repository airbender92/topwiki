package com.topwiki.iam.repository;

import com.topwiki.iam.model.entity.Role;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends MongoRepository<Role, String> {

    Optional<Role> findByCode(String code);

    List<Role> findByIdIn(List<String> ids);
    
    boolean existsByCode(String code);
}
