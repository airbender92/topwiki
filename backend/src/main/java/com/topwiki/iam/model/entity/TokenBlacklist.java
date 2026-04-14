package com.topwiki.iam.model.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "token_blacklist")
public class TokenBlacklist {

    @Id
    private String id;

    @Indexed(unique = true)
    private String jti;

    private String userId;

    private String tokenType; // ACCESS or REFRESH

    private String reason; // LOGOUT, FORCE_LOGOUT, PASSWORD_CHANGE

    @Indexed(expireAfter = "0s")
    private Instant expireAt;
}
