package com.topwiki.iam.service.impl;

import com.topwiki.iam.exception.BusinessException;
import com.topwiki.iam.exception.ErrorCode;
import com.topwiki.iam.model.dto.request.CreateProjectRequest;
import com.topwiki.iam.model.dto.request.UpdateProjectRequest;
import com.topwiki.iam.model.entity.Project;
import com.topwiki.iam.repository.ProjectRepository;
import com.topwiki.iam.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Project> getProjects(Pageable pageable, String code, String name) {
        Query query = new Query();
        if (code != null && !code.isEmpty()) {
            query.addCriteria(Criteria.where("code").regex(code, "i"));
        }
        if (name != null && !name.isEmpty()) {
            query.addCriteria(Criteria.where("name").regex(name, "i"));
        }
        
        // 计算总数
        long count = mongoTemplate.count(query, Project.class);
        
        // 应用分页
        query.with(pageable);
        
        // 执行查询
        List<Project> projects = mongoTemplate.find(query, Project.class);
        
        // 构建分页结果
        return new org.springframework.data.domain.PageImpl<>(projects, pageable, count);
    }

    @Override
    public Optional<Project> getProjectById(String id) {
        return projectRepository.findById(id);
    }

    @Override
    public List<Project> getAllEnabledProjects() {
        Query query = new Query();
        query.addCriteria(Criteria.where("enabled").is(true));
        return mongoTemplate.find(query, Project.class);
    }

    @Override
    public Project createProject(CreateProjectRequest request) {
        // 检查项目代码是否已存在
        if (projectRepository.existsByCode(request.getCode())) {
            throw new BusinessException(ErrorCode.PROJECT_CODE_ALREADY_EXISTS);
        }

        Project project = new Project();
        project.setCode(request.getCode());
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setSubAppEntry(request.getSubAppEntry());
        project.setActiveRule(request.getActiveRule());
        project.setEnabled(request.isEnabled());
        project.setCreatedAt(Instant.now());
        project.setUpdatedAt(Instant.now());

        return projectRepository.save(project);
    }

    @Override
    public Project updateProject(String id, UpdateProjectRequest request) {
        Project project = projectRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PROJECT_NOT_FOUND));

        if (request.getName() != null) {
            project.setName(request.getName());
        }

        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        if (request.getSubAppEntry() != null) {
            project.setSubAppEntry(request.getSubAppEntry());
        }

        if (request.getActiveRule() != null) {
            project.setActiveRule(request.getActiveRule());
        }

        if (request.getEnabled() != null) {
            project.setEnabled(request.getEnabled());
        }

        project.setUpdatedAt(Instant.now());
        return projectRepository.save(project);
    }

    @Override
    public void deleteProject(String id) {
        Project project = projectRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PROJECT_NOT_FOUND));
            
            projectRepository.delete(project);
    }
}
