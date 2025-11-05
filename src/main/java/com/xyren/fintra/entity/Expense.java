package com.xyren.fintra.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "expenses")
public class Expense {

    @Id
    private String id;

    @NotNull(message = "User ID is required")
    private String userId;      // Links to the owner user

    @NotNull(message = "Category ID is required")
    private String categoryId;  // Links to the category

    @NotNull(message = "Amount is required")
    @Min(value = 0, message = "Amount must be greater than or equal to 0")
    private Double amount;

    @Size(max = 255, message = "Description too long")
    private String description;

    @NotNull(message = "Date is required")
    private Date date;

    @NotNull(message = "Last updated date is required")
    private Date updatedAt;

    @NotNull(message = "Last updated date is required")
    private Date createdAt;
}
