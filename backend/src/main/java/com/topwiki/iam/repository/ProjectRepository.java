package com.topwiki.iam.repository;

import com.topwiki.iam.model.entity.Project;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ProjectRepository extends MongoRepository<Project, String> {

    Optional<Project> findByCode(String code);

    boolean existsByCode(String code);
}
