package com.restaurant_backend.users.repository;

import com.restaurant_backend.users.entity.Role;
import com.restaurant_backend.users.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    Optional<User> findByRole(Role role);

    Optional<User> findById(Integer id);

    boolean existsByEmail(String email);
}
