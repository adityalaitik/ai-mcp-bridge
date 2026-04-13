package com.example.ai.service;

import com.example.ai.model.McpRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiResponseParser {

    private final ObjectMapper objectMapper;

    /**
     * Attempts to parse the response text as a JSON tool request.
     * Extracts JSON if it's wrapped in markdown blocks.
     *
     * @param responseText The raw text response from Gemini.
     * @return McpRequest if parsed successfully, null otherwise.
     */
    public McpRequest parseIfToolCall(String responseText) {
        if (responseText == null || responseText.isBlank()) {
            return null;
        }

        String cleanedText = cleanMarkdown(responseText);

        try {
            // First check if it looks like a JSON object
            if (cleanedText.trim().startsWith("{") && cleanedText.trim().endsWith("}")) {
                JsonNode rootNode = objectMapper.readTree(cleanedText);
                
                // Check if it matches the expected tool call structure
                if (rootNode.has("tool") && rootNode.has("input")) {
                    log.info("Detected tool call in response: {}", rootNode.get("tool").asText());
                    return objectMapper.treeToValue(rootNode, McpRequest.class);
                }
            }
        } catch (JsonProcessingException e) {
            log.debug("Response is not a valid JSON tool call. Treating as plain text.");
        }
        
        return null;
    }

    /**
     * Removes markdown JSON formatting if the LLM provided it.
     */
    private String cleanMarkdown(String text) {
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }
}
