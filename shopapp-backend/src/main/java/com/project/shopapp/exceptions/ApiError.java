package com.project.shopapp.exceptions;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiError {
    private int status;         // HTTP status code
    private String error;       // Error name (NOT_FOUND, BAD_REQUEST,…)
    private String message;     // Error message
    private LocalDateTime timestamp; 
    private String path;        // request URL
    private List<String> errors;
}
