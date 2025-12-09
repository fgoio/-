package com.yupi.yuaiagent.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * MCP错误模型，包含错误代码和错误信息
 */
@Data
public class MCPError {
    @JsonProperty("code")
    private int code;

    @JsonProperty("message")
    private String message;

    public MCPError() {}

    public MCPError(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
