package com.yupi.yuaiagent.mcp.config;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MCP服务器配置类，提供类型安全的MCP服务器配置
 */
@Data
public class MCPServerConfig {

    /**
     * 启动命令（用于本地STDIO类型）
     */
    private String command;

    /**
     * 命令参数列表（用于本地STDIO类型）
     */
    private List<String> args = new ArrayList<>();

    /**
     * 环境变量映射（用于本地STDIO类型）
     */
    private Map<String, String> env;

    /**
     * MCP服务器类型：stdio（本地进程）或 http（远程HTTP服务器）
     */
    private String type = "stdio";

    /**
     * 通信策略类型，默认为stdio
     */
    private String strategy = "stdio";

    /**
     * 连接超时时间（毫秒），默认为10秒
     */
    private long timeout = 10000;

    /**
     * 是否启用重试机制
     */
    private boolean retryEnabled = false;

    /**
     * 重试次数
     */
    private int retryCount = 3;

    /**
     * 重试间隔（毫秒）
     */
    private long retryInterval = 1000;

    // 以下字段用于HTTP类型的MCP服务器

    /**
     * MCP服务器URL（用于HTTP类型）
     */
    private String url;

    /**
     * HTTP请求头（用于HTTP类型）
     */
    private Map<String, String> headers;

    /**
     * 输入参数配置（用于HTTP类型）
     */
    private List<Map<String, Object>> inputs;
}
