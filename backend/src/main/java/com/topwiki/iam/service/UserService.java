package com.topwiki.iam.service;

import com.topwiki.iam.model.entity.User;
import com.topwiki.iam.model.dto.request.CreateUserRequest;
import com.topwiki.iam.model.dto.request.UpdateUserRequest;
import com.topwiki.iam.model.dto.response.UserInfoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Page<User> getUsers(Pageable pageable, String username, String email);
    
    Optional<User> getUserById(String id);
    
    User createUser(CreateUserRequest request);
    
    User updateUser(String id, UpdateUserRequest request);
    
    void deleteUser(String id);
    
    UserInfoResponse getUserInfo(String userId);
}
