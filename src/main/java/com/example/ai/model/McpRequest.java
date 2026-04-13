package com.example.ai.model;

import lombok.Data;
import java.util.Map;

/**
 * Represents a tool execution request directed to the MCP server.
 */
@Data
public class McpRequest {
    private String tool;
    private Map<String, Object> input;
}
