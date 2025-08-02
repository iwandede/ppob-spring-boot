package com.example.ppob.domain.repository;

import com.example.ppob.domain.dto.user.UserRequest;
import com.example.ppob.domain.dto.user.UserResponse;
import com.example.ppob.infrastructure.db.entities.UserEntity;
import com.example.ppob.infrastructure.exception.ResourceNotFoundException;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    default UserResponse createUser(UserRequest user) {
        UserEntity userEntity = new UserEntity();
        userEntity.setPassword(user.getPassword());
        userEntity.setEmail(user.getEmail());
        userEntity.setPhoneNumber(user.getPhoneNumber());
        save(userEntity);

        UserResponse response = new UserResponse();

        response.setUserId(userEntity.getId().toString());
        response.setEmail(userEntity.getEmail());
        response.setPhoneNumber(userEntity.getPhoneNumber());
        return response;
    }

    default UserEntity updateUser(String userId, UserRequest userRequest) {
        UUID uuid = UUID.fromString(userId);
        UserEntity userEntity = findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        userEntity.setPassword(userRequest.getPassword());
        userEntity.setEmail(userRequest.getEmail());
        userEntity.setPhoneNumber(userRequest.getPhoneNumber());
        return save(userEntity);
    }

    default String deleteUser(String userId) {
        UUID uuid = UUID.fromString(userId);
        findById(uuid).ifPresent(this::delete);
        return "User deleted successfully";
    }

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findActiveUserByEmail(String email);

    Optional<UserEntity> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.phoneNumber = :phoneNumber AND u.status = 'ACTIVE'")
    Optional<UserEntity> findActiveUserByPhoneNumber(@Param("phoneNumber") String phoneNumber);

}