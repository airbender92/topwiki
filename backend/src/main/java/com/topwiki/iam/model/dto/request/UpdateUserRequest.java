package com.topwiki.iam.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UpdateUserRequest {

    @Email(message = "Invalid email format")
    private String email;

    private String nickname;
    
    private String avatar;
    
    private List<String> roleIds;
    
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
