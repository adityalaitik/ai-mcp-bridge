package com.example.ai.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiRequest {
    @NotBlank(message = "Message cannot be blank")
    private String message;
}
