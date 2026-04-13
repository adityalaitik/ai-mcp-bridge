package com.example.ai.controller;

import com.example.ai.model.AiRequest;
import com.example.ai.model.AiResponse;
import com.example.ai.model.McpRequest;
import com.example.ai.service.GeminiResponseParser;
import com.example.ai.service.GeminiService;
import com.example.ai.service.McpExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AiController {

    private final GeminiService geminiService;
    private final GeminiResponseParser responseParser;
    private final McpExecutionService mcpExecutionService;

    @PostMapping("/chat")
    public Mono<AiResponse> chat(@Valid @RequestBody AiRequest request) {
        log.info("Received chat request: {}", request.getMessage());

        // 1. Call Gemini LLM
        return geminiService.generateContent(request.getMessage())
                .flatMap(geminiText -> {
                    // 2. Parse response to see if it's a tool execution request
                    McpRequest toolRequest = responseParser.parseIfToolCall(geminiText);

                    // 3. If it's a tool request, call the MCP server
                    if (toolRequest != null) {
                        return mcpExecutionService.executeTool(toolRequest.getTool(), toolRequest.getInput())
                                .map(mcpResult -> new AiResponse(
                                        "Tool execution completed.", 
                                        mcpResult, 
                                        true
                                ));
                    }

                    // 4. Otherwise, return the standard text response
                    return Mono.just(new AiResponse(geminiText, null, false));
                });
    }
}
