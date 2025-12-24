package com.ntu.loadbalancer.backend.repositories;

import com.ntu.loadbalancer.backend.models.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Users
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    List<UserEntity> findByRole(UserEntity.Role role);

    @Query("SELECT u FROM UserEntity u WHERE u.lastSync IS NULL OR u.lastSync < u.updatedAt")
    List<UserEntity> findUnsyncedUsers();

    @Query("SELECT u FROM UserEntity u WHERE u.lastLogin > :since")
    List<UserEntity> findRecentlyActiveUsers(LocalDateTime since);
}
