package com.xyren.fintra.controller;

import com.xyren.fintra.entity.User;
import com.xyren.fintra.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get current logged-in user
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        String username = getCurrentUsername();
        Optional<User> userOpt = userService.getUserByUserName(username);
        return userOpt
                .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Update current logged-in user
    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(@RequestBody User updatedUser) {
        String username = getCurrentUsername();
        Optional<User> existingUserOpt = userService.getUserByUserName(username);

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            // selectively update fields
            if (updatedUser.getUserName() != null && !updatedUser.getUserName().isBlank()) {
                existingUser.setUserName(updatedUser.getUserName());
            }
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
                existingUser.setPassword(updatedUser.getPassword()); // will be encoded in service
            }
            if (updatedUser.getRoles() != null && !updatedUser.getRoles().isEmpty()) {
                existingUser.setRoles(updatedUser.getRoles());
            }
            User savedUser = userService.updateUser(existingUser.getId(), existingUser);
            return new ResponseEntity<>(savedUser, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Delete current logged-in user
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteCurrentUser() {
        String username = getCurrentUsername();
        Optional<User> existingUserOpt = userService.getUserByUserName(username);
        if (existingUserOpt.isPresent()) {
            userService.deleteUser(existingUserOpt.get().getId());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Helper method to get logged-in username
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName(); // returns username (used in authentication)
    }
}
