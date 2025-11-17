package com.example.repository.sql;

import com.example.domain.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserSQLRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findFirstByEmail(String email);

}
