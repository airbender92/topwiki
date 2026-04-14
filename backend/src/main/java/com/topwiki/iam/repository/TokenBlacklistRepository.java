package com.topwiki.iam.repository;

import com.topwiki.iam.model.entity.TokenBlacklist;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TokenBlacklistRepository extends MongoRepository<TokenBlacklist, String> {

    boolean existsByJti(String jti);
}
