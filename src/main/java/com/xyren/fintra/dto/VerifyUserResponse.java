package com.xyren.fintra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyUserResponse {
    private boolean valid;
    private String message;
    private String token;
}