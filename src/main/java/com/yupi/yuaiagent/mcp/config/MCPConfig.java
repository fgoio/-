package com.yupi.yuaiagent.mcp.config;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP配置类，管理所有MCP服务器配置，提供类型安全的配置访问
 */
@Data
public class MCPConfig {
    
    /**
     * MCP服务器配置映射，键为服务器名称
     */
    private Map<String, MCPServerConfig> mcpServers = new HashMap<>();
    
    /**
     * 是否启用MCP服务，默认为true
     */
    private boolean enabled = true;
    
    /**
     * 默认通信策略，默认为stdio
     */
    private String defaultStrategy = "stdio";
    
    /**
     * 获取服务器配置
     * 
     * @param serverName 服务器名称
     * @return 服务器配置，如果不存在则返回null
     */
    public MCPServerConfig getServerConfig(String serverName) {
        return mcpServers.get(serverName);
    }
    
    /**
     * 添加或更新服务器配置
     * 
     * @param serverName 服务器名称
     * @param config 服务器配置
     */
    public void addServerConfig(String serverName, MCPServerConfig config) {
        mcpServers.put(serverName, config);
    }
    
    /**
     * 移除服务器配置
     * 
     * @param serverName 服务器名称
     */
    public void removeServerConfig(String serverName) {
        mcpServers.remove(serverName);
    }
    
    /**
     * 检查服务器配置是否存在
     * 
     * @param serverName 服务器名称
     * @return 是否存在
     */
    public boolean hasServerConfig(String serverName) {
        return mcpServers.containsKey(serverName);
    }
}
