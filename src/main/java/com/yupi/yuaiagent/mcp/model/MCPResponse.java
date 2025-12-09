package com.yupi.yuaiagent.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * MCP响应模型，包含JSON-RPC版本、ID、结果和错误
 */
@Data
public class MCPResponse {
    @JsonProperty("jsonrpc")
    private String jsonrpc = "2.0";

    @JsonProperty("id")
    private String id;

    @JsonProperty("result")
    private Object result;

    @JsonProperty("error")
    private MCPError error;

    // 成功响应构造器
    public static MCPResponse success(String id, Object result) {
        MCPResponse response = new MCPResponse();
        response.setId(id);
        response.setResult(result);
        return response;
    }

    // 错误响应构造器
    public static MCPResponse error(String id, int code, String message) {
        MCPResponse response = new MCPResponse();
        response.setId(id);
        response.setError(new MCPError(code, message));
        return response;
    }
}
