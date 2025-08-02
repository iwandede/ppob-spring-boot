package com.example.ppob.adapter.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.ppob.domain.dto.BaseResponse;
import com.example.ppob.domain.dto.user.UserRequest;
import com.example.ppob.domain.dto.user.UserResponse;
import com.example.ppob.domain.service.UserService;
import com.example.ppob.infrastructure.lib.constants.HTTP;
import com.example.ppob.infrastructure.lib.constants.PPOBMessage;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "User Controller", description = "API untuk manajemen user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/create-user")
    public ResponseEntity<BaseResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest userRequest) {
        try {
            UserResponse userResponse = userService.createUser(userRequest);

            return BaseResponse.success(userResponse);
        } catch (Exception e) {
            e.getMessage();
            return BaseResponse.error(
                    HTTP.Codes.INTERNAL_SERVER_ERROR,
                    PPOBMessage.Msg.REQUEST_SUCCESS,
                    e);
        }

    }
}
