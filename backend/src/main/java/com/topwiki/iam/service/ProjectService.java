package com.topwiki.iam.service;

import com.topwiki.iam.model.entity.Project;
import com.topwiki.iam.model.dto.request.CreateProjectRequest;
import com.topwiki.iam.model.dto.request.UpdateProjectRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    Page<Project> getProjects(Pageable pageable, String code, String name);
    
    Optional<Project> getProjectById(String id);
    
    List<Project> getAllEnabledProjects();
    
    Project createProject(CreateProjectRequest request);
    
    Project updateProject(String id, UpdateProjectRequest request);
    
    void deleteProject(String id);
}
