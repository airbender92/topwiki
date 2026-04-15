package com.topwiki.iam.model.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UpdatePermissionRequest {

    @Size(min = 2, max = 100, message = "Permission name must be between 2 and 100 characters")
    private String name;

    private String description;

    private String parentId;

    private int level;

    private String path;

    private String component;

    private String icon;

    private Boolean hidden;

    private int sort;

    private List<String> childrenIds;
}
