package com.finance.finance_be.auth;

import com.finance.finance_be.auth.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);

    @Query("select u.enabled from AppUser u where u.id = :id")
    Optional<Boolean> findEnabledFlagById(Long id);

    boolean existsByEmail(String email);
}