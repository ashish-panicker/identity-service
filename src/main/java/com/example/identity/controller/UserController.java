package com.example.identity.controller;

import com.example.identity.dto.request.CreateUserRequest;
import com.example.identity.dto.response.ApiResponse;
import com.example.identity.dto.response.UserResponse;
import com.example.identity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ApiResponse<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        return ApiResponse.success(userService.createUser(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(@PathVariable String id) {
        return ApiResponse.success(userService.getUserById(id));
    }

    @GetMapping("/email/{email}")
    public ApiResponse<UserResponse> getUserByEmail(@PathVariable String email) {
        return ApiResponse.success(userService.getUserByEmail(email));
    }

    @GetMapping
    public ApiResponse<Page<UserResponse>> listUsers(Pageable pageable) {
        return ApiResponse.success(userService.listUsers(pageable));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ApiResponse.success(null);
    }

    @PatchMapping("/{id}/restore")
    public ApiResponse<Void> restoreUser(@PathVariable String id) {
        userService.restoreUser(id);
        return ApiResponse.success(null);
    }
}
