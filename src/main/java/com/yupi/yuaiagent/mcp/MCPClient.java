package com.yupi.yuaiagent.mcp;

import com.yupi.yuaiagent.mcp.model.MCPRequest;
import com.yupi.yuaiagent.mcp.model.MCPResponse;
import com.yupi.yuaiagent.mcp.model.MCPTool;
import com.yupi.yuaiagent.mcp.strategy.MCPCommunicationStrategy;
import com.yupi.yuaiagent.mcp.strategy.MCPStrategyFactory;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * MCP客户端，管理与单个MCP服务器的连接和通信
 * 采用策略模式，支持不同的通信方式（如STDIO、SSE等）
 */
@Slf4j
public class MCPClient {

    private final String serverName;
    private MCPCommunicationStrategy communicationStrategy;
    private boolean initialized = false;

    /**
     * 构造函数，使用默认的STDIO通信策略
     * 
     * @param serverName 服务器名称
     */
    public MCPClient(String serverName) {
        this.serverName = serverName;
        this.communicationStrategy = MCPStrategyFactory.createStrategy("stdio", serverName);
    }

    /**
     * 构造函数，使用指定的通信策略
     * 
     * @param serverName            服务器名称
     * @param communicationStrategy 通信策略
     */
    public MCPClient(String serverName, MCPCommunicationStrategy communicationStrategy) {
        this.serverName = serverName;
        this.communicationStrategy = communicationStrategy;
    }

    /**
     * 设置通信策略
     * 
     * @param communicationStrategy 通信策略
     */
    public void setCommunicationStrategy(MCPCommunicationStrategy communicationStrategy) {
        this.communicationStrategy = communicationStrategy;
    }

    /**
     * 连接到MCP服务器
     * 
     * @param command 命令
     * @param args    命令参数
     * @return 是否连接成功
     */
    public boolean connect(String command, List<String> args) {
        try {
            log.debug("连接MCP服务器: {} - {}", serverName, command);
            log.debug("参数: {}", args);

            // 如果是第一次连接，根据命令类型推断通信策略
            if (communicationStrategy == null) {
                communicationStrategy = MCPStrategyFactory.inferStrategy(command, serverName);
            }

            boolean connected = communicationStrategy.connect(command, args);
            if (connected) {
                initialized = true;
                log.debug("✅ MCP客户端连接成功: {}", serverName);
            }
            return connected;

        } catch (Exception e) {
            log.error("❌ 连接MCP服务器失败: {}", serverName, e);
            return false;
        }
    }

    /**
     * 调用MCP工具，带重试机制和容错处理
     * 
     * @param toolName  工具名称
     * @param arguments 工具参数
     * @return 工具调用结果
     */
    public Object callTool(String toolName, Map<String, Object> arguments) throws IOException {
        if (!initialized) {
            throw new IllegalStateException("MCP客户端未初始化");
        }

        log.debug("调用MCP工具: {} - {}", serverName, toolName);

        // 重试配置，可从配置中获取
        int maxRetries = 3;
        long retryInterval = 1000;

        for (int retry = 0; retry <= maxRetries; retry++) {
            try {
                MCPRequest request = new MCPRequest(
                        "tools/call",
                        Map.of("name", toolName, "arguments", arguments));

                communicationStrategy.sendRequest(request);
                MCPResponse response = communicationStrategy.readResponse(30000);

                if (response != null) {
                    if (response.getError() != null) {
                        throw new IOException("工具调用失败: " + response.getError().getMessage());
                    }
                    if (response.getResult() != null) {
                        Map<String, Object> result = (Map<String, Object>) response.getResult();
                        log.debug("✅ 工具调用成功: {} - {}", serverName, toolName);
                        return result.get("content");
                    }
                }

                throw new IOException("工具调用无响应");
            } catch (IOException e) {
                if (retry >= maxRetries) {
                    // 达到最大重试次数，抛出异常
                    log.error("❌ MCP工具调用失败，已达到最大重试次数: {}次，错误: {}", maxRetries, e.getMessage());
                    throw e;
                }

                // 记录重试信息
                log.warn("⚠ MCP工具调用失败，正在重试 ({}/{})... 错误: {}", retry + 1, maxRetries, e.getMessage());

                // 检查连接状态，如果已断开则尝试重新连接
                if (!isConnected()) {
                    log.info("🔄 MCP连接已断开，尝试重新连接...");
                    try {
                        // 重新连接逻辑
                        // 注意：这里需要保存原始的command和args才能重新连接
                        // 实际实现中，应该在MCPClient中保存这些信息
                        log.warn("⚠ 无法自动重新连接，需要外部调用connect方法");
                    } catch (Exception reConnEx) {
                        log.error("❌ 重新连接失败: {}", reConnEx.getMessage());
                    }
                }

                // 等待重试间隔
                try {
                    Thread.sleep(retryInterval);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IOException("重试等待被中断", ie);
                }
            }
        }

        // 理论上不会到达这里，但为了编译通过
        throw new IOException("工具调用失败");
    }

    /**
     * 断开与MCP服务器的连接
     */
    public void disconnect() {
        try {
            if (communicationStrategy != null) {
                communicationStrategy.disconnect();
            }
            initialized = false;
            log.info("MCP客户端已断开: {}", serverName);
        } catch (Exception e) {
            log.error("断开MCP连接时出错: {}", serverName, e);
        }
    }

    /**
     * 获取可用的MCP工具列表
     * 
     * @return 可用工具列表
     */
    public List<MCPTool> getAvailableTools() {
        if (communicationStrategy != null) {
            return communicationStrategy.getAvailableTools();
        }
        return List.of();
    }

    /**
     * 检查客户端是否已连接
     * 
     * @return 是否已连接
     */
    public boolean isConnected() {
        return initialized && communicationStrategy != null && communicationStrategy.isConnected();
    }

    /**
     * 获取服务器名称
     * 
     * @return 服务器名称
     */
    public String getServerName() {
        return serverName;
    }

    /**
     * 获取通信策略
     * 
     * @return 通信策略
     */
    public MCPCommunicationStrategy getCommunicationStrategy() {
        return communicationStrategy;
    }
}
