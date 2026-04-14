package com.topwiki.iam.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {

    private String accessToken;
    private String refreshToken;
    private long expiresIn; // access token expiration in seconds
    private String tokenType;

    public static TokenResponse of(String accessToken, String refreshToken, long expiresInMs) {
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(expiresInMs / 1000)
                .tokenType("Bearer")
                .build();
    }
}
