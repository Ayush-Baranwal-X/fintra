package com.xyren.fintra.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "categories")
public class Category {

    @Id
    private String id;

    @NotNull(message = "User ID is required")
    private String userId;   // links category to a specific user

    @NotBlank(message = "Category name cannot be blank")
    private String name;

    @NotNull(message = "Budget is required")
    @Min(value = 0, message = "Budget must be greater than or equal to 0")
    private Double budget;

    private Date createdAt;
    private Date updatedAt;

    private Date lastNotifiedAt;
}
