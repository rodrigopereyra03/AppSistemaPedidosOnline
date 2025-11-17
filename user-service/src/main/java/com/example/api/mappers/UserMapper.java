package com.example.api.mappers;

import com.example.api.dto.UserRequest;
import com.example.api.dto.UserResponse;
import com.example.domain.models.User;
import com.example.events.UserCreatedEvent;

import java.time.LocalDateTime;

public class UserMapper {
    public static User toEntity(UserRequest request) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }

    public static UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .build();
    }

    public static UserCreatedEvent toEvent(User user) {
        return new UserCreatedEvent(
                user.getId(),
                user.getEmail(),
                user.getFirstName() + " " + user.getLastName(),
                LocalDateTime.now()
        );
    }
}
