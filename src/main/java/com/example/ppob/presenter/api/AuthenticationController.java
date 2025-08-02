package com.example.ppob.adapter.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.ppob.domain.dto.BaseResponse;
import com.example.ppob.domain.dto.authentication.AuthRequest;
import com.example.ppob.domain.dto.authentication.AuthResponse;
import com.example.ppob.domain.dto.user.UserRequest;
import com.example.ppob.domain.dto.user.UserResponse;
import com.example.ppob.domain.service.AuthenticationService;
import com.example.ppob.infrastructure.exception.PPOBCustomException;
import com.example.ppob.infrastructure.lib.constants.PPOBMessage;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Authentication Controller", description = "API untuk otentikasi pengguna")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationManager authenticationManager,
            AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/auth")
    public ResponseEntity<BaseResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest authRequest)
            throws Exception {
        try {

            AuthResponse auth = authenticationService.login(authRequest);
            return BaseResponse.success(auth);

        } catch (PPOBCustomException e) {
            return BaseResponse.error(
                    e.getHttpStatusCode(),
                    PPOBMessage.Msg.REQUEST_ERROR,
                    e.getMessage());
        }

    }

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest userRequest)
            throws Exception {
        try {
            UserResponse userResponse = authenticationService.registerUser(userRequest);

            return BaseResponse.success(userResponse);
        } catch (PPOBCustomException e) {
            e.getMessage();
            return BaseResponse.error(
                    e.getHttpStatusCode(),
                    PPOBMessage.Msg.REQUEST_ERROR,
                    e.getMessage());
        }

    }
}
