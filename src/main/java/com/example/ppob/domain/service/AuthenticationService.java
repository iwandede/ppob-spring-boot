package com.example.ppob.domain.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.ppob.domain.dto.authentication.AuthRequest;
import com.example.ppob.domain.dto.authentication.AuthResponse;
import com.example.ppob.domain.dto.user.UserRequest;
import com.example.ppob.domain.dto.user.UserResponse;
import com.example.ppob.domain.repository.AuthenticationRepository;
import com.example.ppob.domain.repository.UserRepository;
import com.example.ppob.infrastructure.db.entities.UserEntity;
import com.example.ppob.infrastructure.exception.PPOBCustomException;
import com.example.ppob.infrastructure.redis.RedisRepository;
import com.example.ppob.infrastructure.security.JwtTokenProvider;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@Service
public class AuthenticationService {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.refresh-token-secret}")
    private String refreshTokenSecret;

    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationRepository authenticationRepository;
    private final UserRepository userRepository;
    private final RedisRepository redisRepository;

    @Autowired
    public AuthenticationService(AuthenticationRepository authenticationRepository,
            JwtTokenProvider jwtTokenProvider,
            UserRepository userRepository,
            RedisRepository redisRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationRepository = authenticationRepository;
        this.userRepository = userRepository;
        this.redisRepository = redisRepository;
    }

    public UserResponse getById(String id) throws PPOBCustomException {
        try {
            UserEntity user = authenticationRepository.findByUUID(UUID.fromString(id));

            UserResponse response = new UserResponse();
            response.setUserId(user.getId().toString());
            response.setEmail(user.getEmail());
            response.setPhoneNumber(user.getPhoneNumber());

            return response;
        } catch (PPOBCustomException e) {
            throw new PPOBCustomException(401, "User not founds: " + e);
        }
    }

    public AuthResponse login(AuthRequest credentials) throws PPOBCustomException {
        try {

            UserEntity user = authenticationRepository.findByEmailOrPhoneNumber(credentials.getEmail());
            if (user == null) {
                throw new PPOBCustomException(401, "User not found with email: " + credentials.getEmail());
            }

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String plainPasswordWithSecret = credentials.getPassword();

            if (encoder.matches(plainPasswordWithSecret, user.getPassword()) == false) {
                throw new PPOBCustomException(401, "Invalid password for email: " + credentials.getEmail());
            }

            // Generate JWT tokens
            String accessToken = jwtTokenProvider.generateToken(user.getId().toString());
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId().toString());

            // save to redis
            redisRepository.saveDataWithExpiry("session:" + user.getId().toString(), refreshToken,
                    jwtTokenProvider.getAccessTokenExpirationTime(), TimeUnit.MILLISECONDS);

            // Create response
            AuthResponse authResponse = new AuthResponse();
            authResponse.setId(user.getId().toString());
            authResponse.setAccessToken(accessToken);
            authResponse.setRefreshToken(refreshToken);
            authResponse.setExpiresIn(jwtTokenProvider.getAccessTokenExpirationTime());

            return authResponse;
        } catch (RuntimeException e) {
            throw new PPOBCustomException(401, e.getMessage());
        }
    }

    public UserResponse registerUser(UserRequest user) throws Exception {
        try {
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
        } catch (PPOBCustomException e) {
            throw new PPOBCustomException(400, e.getMessage());
        }
    }
}