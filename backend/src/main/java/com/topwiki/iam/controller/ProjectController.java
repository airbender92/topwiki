package com.topwiki.iam.controller;

import com.topwiki.iam.model.dto.request.CreateProjectRequest;
import com.topwiki.iam.model.dto.request.UpdateProjectRequest;
import com.topwiki.iam.model.dto.response.ApiResponse;
import com.topwiki.iam.model.entity.Project;
import com.topwiki.iam.service.ProjectService;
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

@Tag(name = "Project Management", description = "Project and sub-app management APIs")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @Operation(summary = "Get projects with pagination and search")
    @GetMapping
    public ApiResponse<Page<Project>> getProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name) {
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        Page<Project> projects = projectService.getProjects(pageable, code, name);
        return ApiResponse.success(projects);
    }

    @Operation(summary = "Get all enabled projects")
    @GetMapping("/enabled")
    public ApiResponse<List<Project>> getAllEnabledProjects() {
        List<Project> projects = projectService.getAllEnabledProjects();
        return ApiResponse.success(projects);
    }

    @Operation(summary = "Get project by ID")
    @GetMapping("/{id}")
    public ApiResponse<Project> getProjectById(@PathVariable String id) {
        Project project = projectService.getProjectById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return ApiResponse.success(project);
    }

    @Operation(summary = "Create a new project")
    @PostMapping
    public ApiResponse<Project> createProject(@Valid @RequestBody CreateProjectRequest request) {
        Project project = projectService.createProject(request);
        return ApiResponse.success(project);
    }

    @Operation(summary = "Update project by ID")
    @PutMapping("/{id}")
    public ApiResponse<Project> updateProject(@PathVariable String id, @Valid @RequestBody UpdateProjectRequest request) {
        Project project = projectService.updateProject(id, request);
        return ApiResponse.success(project);
    }

    @Operation(summary = "Delete project by ID")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable String id) {
        projectService.deleteProject(id);
        return ApiResponse.success("Project deleted successfully");
    }
}
