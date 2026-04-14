package com.topwiki.iam.model.entity;

import com.topwiki.iam.model.enums.UserStatus;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    private String passwordHash;

    private String nickname;

    private String avatar;

    private String phone;

    private UserStatus status = UserStatus.ACTIVE;

    private List<String> roleIds = new ArrayList<>();

    private Instant lastLoginAt;

    private String lastLoginIp;

    private int loginFailCount = 0;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
