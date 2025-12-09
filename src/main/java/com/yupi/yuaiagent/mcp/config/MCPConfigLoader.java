package com.yupi.yuaiagent.mcp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * MCP配置加载器，负责从JSON文件加载MCP配置
 */
@Slf4j
@Component
public class MCPConfigLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 从类路径加载mcp-servers.json配置文件
     *
     * @return MCPConfig对象，如果加载失败则返回默认配置
     */
    public MCPConfig loadConfig() {
        return loadConfig("mcp-servers.json");
    }

    /**
     * 从指定路径加载MCP配置文件
     *
     * @param configPath 配置文件路径（类路径）
     * @return MCPConfig对象，如果加载失败则返回默认配置
     */
    public MCPConfig loadConfig(String configPath) {
        try {
            // 使用Spring的ClassPathResource加载类路径下的资源文件
            ClassPathResource resource = new ClassPathResource(configPath);

            // 检查文件是否存在
            if (!resource.exists()) {
                log.warn("⚠ MCP配置文件 {} 不存在，使用默认配置", configPath);
                return new MCPConfig();
            }

            // 读取文件内容并解析为MCPConfig对象
            try (InputStream inputStream = resource.getInputStream()) {
                return objectMapper.readValue(inputStream, MCPConfig.class);
            }
        } catch (IOException e) {
            log.error("⚠ 加载MCP配置文件失败: {}", e.getMessage());
            return new MCPConfig();
        }
    }

    /**
     * 验证配置的有效性
     *
     * @param config 要验证的MCP配置
     * @return 配置是否有效
     */
    public boolean validateConfig(MCPConfig config) {
        // 检查必要字段
        if (config == null || config.getMcpServers() == null) {
            return false;
        }

        // 验证每个服务器配置
        for (Map.Entry<String, MCPServerConfig> entry : config.getMcpServers().entrySet()) {
            MCPServerConfig serverConfig = entry.getValue();
            if (serverConfig == null) {
                log.warn("⚠ 服务器 {} 配置为空", entry.getKey());
                return false;
            }
        }

        return true;
    }
}