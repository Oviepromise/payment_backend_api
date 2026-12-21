package com.payment_api.payment_backend_api.repositories;

import com.payment_api.payment_backend_api.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Used by CustomUserDetailsService and AuthService.login()
    Optional<User> findByEmail(String email);

    // Used by AuthService.register() to check for duplicates
    boolean existsByEmail(String email);
}