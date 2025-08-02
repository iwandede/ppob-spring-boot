package com.example.ppob.domain.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.ppob.infrastructure.db.entities.UserEntity;

@Repository
public interface AuthenticationRepository extends JpaRepository<UserEntity, UUID> {

    UserEntity findUserById(String id);

    UserEntity findById(String id);

    @Query("SELECT u FROM UserEntity u WHERE u.id = :id")
    UserEntity findByUUID(UUID id);

    @Query("SELECT u FROM UserEntity u WHERE (u.email = :email OR u.phoneNumber = :email)")
    UserEntity findByEmailOrPhoneNumber(String email);

    Optional<UserEntity> findActiveUserByEmail(String email);

    UserEntity findByEmailAndPassword(String email, String password);

}
