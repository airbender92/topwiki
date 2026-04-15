package com.topwiki.iam.model.dto.response;

import com.topwiki.iam.model.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {

    private String id;
    private String username;
    private String email;
    private String nickname;
    private String avatar;
    private UserStatus status;
    private List<String> roleIds;
    private List<String> roles;
    private List<String> permissions;
    private Instant lastLoginAt;
    private Instant createdAt;
}
