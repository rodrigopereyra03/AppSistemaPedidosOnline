package com.example.repository;

import com.example.domain.models.User;

import java.util.List;
import java.util.Optional;

public interface IUserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    void deleteById(Long id);

    boolean existsById(Long id);

    Optional<User> findFirstByEmail(String email);

    boolean existsByEmail(String email);
}
