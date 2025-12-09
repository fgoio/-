package com.yupi.yuaiagent.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * MCP输入参数架构
 */
@Data
public class InputSchema {
    @JsonProperty("type")
    private String type;

    @JsonProperty("description")
    private String description;

    @JsonProperty("required")
    private boolean required;

    @JsonProperty("properties")
    private Object properties;

    @JsonProperty("items")
    private Object items;
}
