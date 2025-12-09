package com.yupi.yuaiagent.mcp.strategy;

import lombok.extern.slf4j.Slf4j;

/**
 * MCP通信策略工厂类，用于创建不同类型的通信策略实例
 * 简单工厂模式，根据策略类型返回对应的策略实例
 */
@Slf4j
public class MCPStrategyFactory {
    
    /**
     * 创建MCP通信策略实例
     * 
     * @param strategyType 策略类型，如"stdio"、"sse"等
     * @param serverName 服务器名称
     * @return 通信策略实例
     */
    public static MCPCommunicationStrategy createStrategy(String strategyType, String serverName) {
        if (strategyType == null) {
            log.info("策略类型为空，使用默认策略: stdio");
            return new STDIOCommunicationStrategy(serverName);
        }
        
        switch (strategyType.toLowerCase()) {
            case "stdio":
                log.debug("创建STDIO通信策略实例: {}", serverName);
                return new STDIOCommunicationStrategy(serverName);
            case "sse":
                log.debug("创建SSE通信策略实例: {}", serverName);
                // 未来实现SSE通信策略
                // return new SSECommunicationStrategy(serverName);
                log.warn("SSE通信策略暂未实现，使用默认策略: stdio");
                return new STDIOCommunicationStrategy(serverName);
            default:
                log.warn("未知的策略类型: {}, 使用默认策略: stdio", strategyType);
                return new STDIOCommunicationStrategy(serverName);
        }
    }
    
    /**
     * 根据命令类型自动推断策略类型
     * 
     * @param command 命令
     * @param serverName 服务器名称
     * @return 通信策略实例
     */
    public static MCPCommunicationStrategy inferStrategy(String command, String serverName) {
        if (command == null) {
            return new STDIOCommunicationStrategy(serverName);
        }
        
        // 如果是java命令，通常使用stdio
        if (command.toLowerCase().contains("java")) {
            return new STDIOCommunicationStrategy(serverName);
        }
        
        // 如果是npx命令，通常使用stdio
        if (command.toLowerCase().contains("npx") || command.toLowerCase().contains("npm")) {
            return new STDIOCommunicationStrategy(serverName);
        }
        
        // 默认使用stdio
        return new STDIOCommunicationStrategy(serverName);
    }
}