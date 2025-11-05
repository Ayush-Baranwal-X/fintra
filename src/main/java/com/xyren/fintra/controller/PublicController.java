package com.xyren.fintra.controller;

import com.xyren.fintra.dto.VerifyUserRequest;
import com.xyren.fintra.dto.VerifyUserResponse;
import com.xyren.fintra.entity.User;
import com.xyren.fintra.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final UserService userService;

    @Autowired
    public PublicController(UserService userService) {
        this.userService = userService;
    }

    // Create a new user (registration)
    @PostMapping("/register")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<VerifyUserResponse> verifyUser(@RequestBody VerifyUserRequest verifyUserRequest) {
        Optional<User> userOpt = userService.getUserByUserName(verifyUserRequest.getUserName());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            boolean passwordMatches = userService.passwordMatches(verifyUserRequest.getPassword(), user.getPassword());

            if (passwordMatches) {
                // Stub token for now (replace with real JWT later)
                String token = "eyJhbGciOiJIUzI1...";
                return ResponseEntity.ok(new VerifyUserResponse(true, "Login successful", token));
            } else {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new VerifyUserResponse(false, "Invalid password", null));
            }
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new VerifyUserResponse(false, "User not found", null));
    }
}
