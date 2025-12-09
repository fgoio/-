package com.yupi.yuaiagent.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * MCP工具模型，包含工具的基本信息和输入输出架构
 */
@Data
public class MCPTool {
    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("input_schema")
    private InputSchema inputSchema;

    @JsonProperty("output_schema")
    private Map<String, Object> outputSchema;

    @JsonProperty("parameters")
    private Map<String, Object> parameters;
}
