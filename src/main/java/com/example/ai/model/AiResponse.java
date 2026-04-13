package com.example.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AiResponse {
    private String response;
    private Object toolResult;
    private boolean isToolExecution;
}
