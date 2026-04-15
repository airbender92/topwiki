package com.topwiki.iam.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateProjectRequest {

    @NotBlank(message = "Project code is required")
    @Size(min = 2, max = 50, message = "Project code must be between 2 and 50 characters")
    private String code;

    @NotBlank(message = "Project name is required")
    @Size(min = 2, max = 100, message = "Project name must be between 2 and 100 characters")
    private String name;

    private String description;

    @NotBlank(message = "Sub app entry is required")
    private String subAppEntry;

    @NotBlank(message = "Active rule is required")
    private String activeRule;

    private boolean enabled = true;
}
