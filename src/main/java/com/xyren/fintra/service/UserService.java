package com.xyren.fintra.service;

import com.xyren.fintra.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User createUser(User user);

    Optional<User> getUserById(String id);

    Optional<User> getUserByEmail(String email);

    Optional<User> getUserByUserName(String userName);

    List<User> getAllUsers();

    User updateUser(String id, User updatedUser);

    void deleteUser(String id);

    boolean passwordMatches(String rawPassword, String encodedPassword);
}