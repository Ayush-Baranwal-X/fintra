package com.xyren.fintra.entity;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @NotBlank(message = "Username cannot be blank")
    @NotNull
    @Indexed(unique = true)
    private String userName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @NotNull
    @Indexed(unique = true)
    private String email;

    @NotBlank(message = "Password is required")
    @NotNull
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Builder.Default
    private List<String> roles = new ArrayList<>();
}