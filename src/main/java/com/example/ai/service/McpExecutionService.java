package com.example.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Service
public class McpExecutionService {

    private final WebClient webClient;

    public McpExecutionService(
            WebClient.Builder webClientBuilder,
            @Value("${mcp.server.url:http://localhost:8080/mcp/execute}") String mcpUrl) {
        this.webClient = webClientBuilder.baseUrl(mcpUrl).build();
    }

    /**
     * Executes the tool on the MCP server.
     *
     * @param toolName Name of the tool to execute.
     * @param input Input arguments for the tool.
     * @return A map representing the JSON response from the MCP server.
     */
    public Mono<Map<String, Object>> executeTool(String toolName, Map<String, Object> input) {
        log.info("Executing tool '{}' on MCP server", toolName);
        
        Map<String, Object> requestBody = Map.of(
                "tool", toolName,
                "input", input
        );

        return webClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .doOnSuccess(res -> log.info("Tool execution successful"))
                .doOnError(err -> log.error("Tool execution failed: {}", err.getMessage()));
    }
}
