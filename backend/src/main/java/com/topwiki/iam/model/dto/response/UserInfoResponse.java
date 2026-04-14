package com.topwiki.iam.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private List<String> roles;
}
