package com.example.service.impl;

import com.example.api.dto.UserRequest;
import com.example.api.dto.UserResponse;
import com.example.api.mappers.UserMapper;
import com.example.config.kafka.UserEventProducer;
import com.example.domain.models.User;
import com.example.events.UserCreatedEvent;
import com.example.repository.IUserRepository;
import com.example.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final IUserRepository userRepository;
    private final UserEventProducer userEventProducer;

    @Override
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered"); //TODO: EXCEPTION PERSONALIZADA
        }

        User user = UserMapper.toEntity(request);
        user = userRepository.save(user);

        UserCreatedEvent event = UserMapper.toEvent(user);
        userEventProducer.sendUserCreatedEvent(event);

        return UserMapper.toResponse(user);
    }
}
