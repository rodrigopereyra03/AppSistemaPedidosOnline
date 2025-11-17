package com.example.service;

import com.example.api.dto.UserRequest;
import com.example.api.dto.UserResponse;

public interface IUserService {
    UserResponse createUser(UserRequest request);

}
