package com.yupi.yuaiagent.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.yuaiagent.mcp.model.MCPTool;
import com.yupi.yuaiagent.tools.tool.AITool;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.tool.FileOperationTool;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP服务，管理与多个MCP服务器的连接和工具调用
 */
@Slf4j
public class MCPService {
    private final Map<String, MCPClient> clients = new ConcurrentHashMap<>();
    private final Map<String, AITool> mcpTools = new ConcurrentHashMap<>();

    public MCPService() {
    }

    /**
     * 连接到MCP服务器
     *  启动 MCP 服务器进程，建立连接并获取可用工具。
     * @param serverName 服务器名称
     * @param command    命令
     * @param args       参数列表
     * @return 连接成功的工具列表
     */
    public List<AITool> connectToServer(String serverName, String command, List<String> args) {
        try {
            log.debug("启动MCP服务器: {} - {}", serverName, command);
            log.debug("参数: {}", args);

            // 清理旧连接
            if (clients.containsKey(serverName)) {
                MCPClient existingClient = clients.get(serverName);
                if (existingClient != null && existingClient.isConnected()) {
                    existingClient.disconnect();
                }
                clients.remove(serverName);
            }

            MCPClient client = new MCPClient(serverName);
            boolean connected = client.connect(command, args);

            if (connected) {
                // 保存到映射中
                clients.put(serverName, client);

                List<MCPTool> mcpToolList = client.getAvailableTools();
                List<AITool> aiTools = convertToAITools(mcpToolList, serverName);

                // 保存工具到 mcpTools 映射
                for (int i = 0; i < mcpToolList.size(); i++) {
                    String toolKey = mcpToolList.get(i).getName(); // 使用工具名称作为key
                    mcpTools.put(toolKey, aiTools.get(i));
                }

                log.debug("✅ 成功连接MCP服务器: {} ({} 个工具)", serverName, aiTools.size());
                return aiTools;
            } else {
                log.debug("⚠️ 连接MCP服务器失败: {}", serverName);
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("❌ 连接MCP服务器异常: {}", serverName, e);
            return Collections.emptyList();
        }
    }

    /**
     *
     * 将 MCP 工具转换为系统统一的AITool接口，便于上层APP调用。
     */
    private List<AITool> convertToAITools(List<MCPTool> mcpTools, String serverName) {
        List<AITool> aiTools = new ArrayList<>();
        MCPClient client = clients.get(serverName);
        if (client == null) {
            return aiTools;
        }
        for (MCPTool mcpTool : mcpTools) {
            MCPToolAdapter aiTool = new MCPToolAdapter(mcpTool, client, serverName);
            aiTools.add(aiTool);
        }
        return aiTools;
    }

    /**
     * 优先解析JSON格式的参数
     * 如果输入是JSON对象，直接解析为Map；否则作为单个参数
     */
    private Map<String, Object> parseInputToParameters(String input) {
        Map<String, Object> parameters = new HashMap<>();

        if (input == null || input.trim().isEmpty()) {
            return parameters;
        }

        // 优先尝试解析JSON
        if (input.trim().startsWith("{")) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> parsed = mapper.readValue(input, Map.class);
                log.debug("✅ 成功解析JSON参数: {}", parsed);
                return parsed;
            } catch (Exception e) {
                log.debug("⚠️ JSON解析失败，使用默认解析: {}", e.getMessage());
            }
        }

        // 如果不是JSON或解析失败，将整个输入作为单个参数
        parameters.put("input", input);
        return parameters;
    }

    /**
     * 调用MCP工具
     */
    public Object callTool(String serverName, String toolName, Map<String, Object> arguments) throws Exception {
        MCPClient client = clients.get(serverName);
        if (client == null) {
            throw new IllegalStateException("MCP服务器未连接: " + serverName);
        }
        return client.callTool(toolName, arguments);
    }

    /**
     * 断开MCP服务器连接
     */
    public void disconnectServer(String serverName) {
        MCPClient client = clients.remove(serverName);
        if (client != null) {
            // 移除相关工具
            List<String> toolsToRemove = new ArrayList<>();
            for (Map.Entry<String, AITool> entry : mcpTools.entrySet()) {
                AITool tool = entry.getValue();
                // 检查工具是否为MCP工具且来自该服务器
                if (tool.getToolCategory() == ToolCategory.MCP && tool instanceof MCPToolAdapter) {
                    MCPToolAdapter mcpToolAdapter = (MCPToolAdapter) tool;
                    MCPClient toolClient = mcpToolAdapter.getMcpClient();
                    if (toolClient != null && serverName.equals(toolClient.getServerName())) {
                        toolsToRemove.add(entry.getKey());
                    }
                }
            }

            for (String toolName : toolsToRemove) {
                AITool tool = mcpTools.remove(toolName);
                if (tool != null) {
                    log.debug("移除MCP工具: {}", toolName);
                }
            }

            client.disconnect();
            log.debug("已断开MCP服务器: {}", serverName);
        }
    }

    /**
     * 获取已连接的服务器列表
     */
    public List<String> getConnectedServers() {
        return new ArrayList<>(clients.keySet());
    }

    /**
     * 获取服务器的工具列表
     */
    public List<AITool> getServerTools(String serverName) {
        List<AITool> tools = new ArrayList<>();
        mcpTools.forEach((name, tool) -> {
            // 检查工具是否为MCP工具且来自该服务器
            if (tool.getToolCategory() == ToolCategory.MCP && tool instanceof MCPToolAdapter) {
                MCPToolAdapter mcpToolAdapter = (MCPToolAdapter) tool;
                MCPClient toolClient = mcpToolAdapter.getMcpClient();
                if (toolClient != null && serverName.equals(toolClient.getServerName())) {
                    tools.add(tool);
                }
            }
        });
        return tools;
    }

    /**
     * 获取所有MCP工具
     */
    public Map<String, AITool> getMCPTools() {
        return new HashMap<>(mcpTools);
    }

    /**
     * 获取可用的工具名称列表
     */
    public List<String> getAvailableToolNames() {
        return new ArrayList<>(mcpTools.keySet());
    }

    /**
     * 关闭所有MCP连接
     */
    public void shutdown() {
        log.info("关闭所有MCP连接...");
        new ArrayList<>(clients.keySet()).forEach(this::disconnectServer);
    }
}
