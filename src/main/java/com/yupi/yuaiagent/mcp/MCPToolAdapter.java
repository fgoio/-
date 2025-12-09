package com.yupi.yuaiagent.mcp;

import com.yupi.yuaiagent.mcp.model.MCPTool;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.AITool;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP工具适配器，将MCPTool封装为AITool以便系统调用
 */
@Slf4j
public class MCPToolAdapter implements AITool {
    @Getter
    private final MCPTool mcpTool;
    @Getter
    private final MCPClient mcpClient;
    @Getter
    private final String serverName;

    // 构造函数
    public MCPToolAdapter(MCPTool mcpTool, MCPClient mcpClient, String serverName) {
        this.mcpTool = mcpTool;
        this.mcpClient = mcpClient;
        this.serverName = serverName;
    }

    @Override
    public String getToolName() {
        return mcpTool.getName();
    }

    @Override
    public String getToolDescription() {
        return mcpTool.getDescription();
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.MCP;
    }

    @Override
    public boolean isEnabled() {
        return mcpClient != null && mcpClient.isConnected();
    }

    /**
     * 执行MCP工具调用
     */
    @Tool(name = "#{target.mcpTool.name}", description = "#{target.mcpTool.description}")
    public ToolResult execute(@ToolParam(description = "工具调用参数") String input) {
        long startTime = System.currentTimeMillis();

        try {
            log.debug("执行MCP工具: {} 输入: {}", getToolName(), input);

            // 🔥 修复：正确解析JSON参数
            Map<String, Object> arguments = parseInputToArguments(input);

            Object result = mcpClient.callTool(mcpTool.getName(), arguments);

            long executionTime = System.currentTimeMillis() - startTime;

            if (result != null) {
                log.debug("MCP工具执行成功: {} 耗时: {}ms", getToolName(), executionTime);
                return ToolResult.success(result.toString(), executionTime, getToolName());
            } else {
                log.debug("MCP工具执行完成(无返回): {} 耗时: {}ms", getToolName(), executionTime);
                return ToolResult.success("执行成功", executionTime, getToolName());
            }

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("MCP工具执行失败: {} 错误: {} 耗时: {}ms", getToolName(), e.getMessage(), executionTime);
            return ToolResult.error("MCP工具执行失败: " + e.getMessage(), executionTime, getToolName());
        }
    }

    /**
     * 解析输入字符串为参数Map
     * 如果输入是JSON格式，直接解析；否则作为单个参数
     */
    private Map<String, Object> parseInputToArguments(String input) {
        Map<String, Object> arguments = new HashMap<>();

        if (input == null || input.trim().isEmpty()) {
            return arguments;
        }

        // 尝试解析JSON
        if (input.trim().startsWith("{")) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                return mapper.readValue(input, Map.class);
            } catch (Exception e) {
                log.debug("输入不是有效JSON，使用默认解析: {}", e.getMessage());
            }
        }

        // 如果不是JSON，将整个输入作为单个参数
        arguments.put("input", input);
        return arguments;
    }
}