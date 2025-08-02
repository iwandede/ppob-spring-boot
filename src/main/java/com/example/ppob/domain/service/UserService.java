package com.example.ppob.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.ppob.domain.dto.user.UserRequest;
import com.example.ppob.domain.dto.user.UserResponse;
import com.example.ppob.domain.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;

@Service
public class UserService {
    @Value("${jwt.secret}")
    private String secret;

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(UserRequest user) throws Exception {
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            throw new Exception("Password and Confirm Password do not match");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(user.getPassword());

        UserRequest newUser = new UserRequest();
        newUser.setEmail(user.getEmail());
        newUser.setPassword(hashedPassword);
        newUser.setPhoneNumber(user.getPhoneNumber());

        UserResponse create = userRepository.createUser(newUser);
        if (create == null) {
            throw new Exception("Failed to create user");
        }

        UserResponse response = new UserResponse();
        response.setUserId(create.getUserId().toString());
        response.setEmail(create.getEmail());
        response.setPhoneNumber(create.getPhoneNumber());

        return response;
    }
}
