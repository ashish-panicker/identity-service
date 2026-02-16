package com.example.identity.service;

import com.example.identity.dto.request.CreateUserRequest;
import com.example.identity.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUserById(String id);

    UserResponse getUserByEmail(String email);

    Page<UserResponse> listUsers(Pageable pageable);

    void deleteUser(String id);

    void restoreUser(String id);
}

