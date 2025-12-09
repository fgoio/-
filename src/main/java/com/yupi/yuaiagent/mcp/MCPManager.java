// 声明包路径，标识该类属于com.yupi.yuaiagent.mcp包
package com.yupi.yuaiagent.mcp;

// 导入Jackson的ObjectMapper，用于JSON序列化和反序列化
import com.fasterxml.jackson.databind.ObjectMapper;
// 导入AITool接口，定义了AI工具的基本规范
import com.yupi.yuaiagent.mcp.config.MCPConfig;
import com.yupi.yuaiagent.mcp.config.MCPConfigLoader;
import com.yupi.yuaiagent.mcp.config.MCPServerConfig;
// 导入AITool接口，定义了AI工具的基本规范
import com.yupi.yuaiagent.tools.tool.AITool;
// 导入Slf4j日志注解，用于日志输出
import lombok.extern.slf4j.Slf4j;
// 导入Spring的ClassPathResource，用于读取类路径下的资源文件
import org.springframework.core.io.ClassPathResource;
// 标识该类为Spring组件，会被自动扫描和管理
import org.springframework.stereotype.Component;

// 导入IO相关类，用于处理输入输出异常
import java.io.IOException;
import java.io.InputStream;
// 导入集合相关类
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP工具管理器，负责管理预定义和自定义的MCP工具连接
 * （类级别的文档注释，说明该类的主要功能）
 */
@Slf4j // 自动生成日志对象，可通过log变量输出日志
@Component // 标记为Spring组件，使其能被依赖注入
public class MCPManager {
    // 声明MCPService对象，用于管理MCP服务器的连接和工具调用
    private final MCPService mcpService;
    // 存储动态服务器的映射（服务器名称 -> 启动命令），使用ConcurrentHashMap保证线程安全
    private final Map<String, String> dynamicServers = new ConcurrentHashMap<>();
    // 类型安全的MCP配置
    private MCPConfig mcpConfig;

    // 注入配置加载器
    private final MCPConfigLoader configLoader;

    /**
     * 使用依赖注入的方式初始化MCPService和配置加载器
     * 
     * @param configLoader MCP配置加载器
     */
    public MCPManager(MCPConfigLoader configLoader) {
        this.mcpService = new MCPService();
        this.configLoader = configLoader;
        this.mcpConfig = loadConfig();
    }

    /**
     * 使用无参构造函数，用于测试和手动创建实例
     */
    public MCPManager() {
        this.mcpService = new MCPService();
        this.configLoader = new MCPConfigLoader();
        this.mcpConfig = loadConfig();
    }

    /**
     * 从配置文件加载MCP配置，使用类型安全的配置类
     * （方法级别的文档注释，说明方法功能）
     */
    private MCPConfig loadConfig() {
        try {
            // 使用配置加载器加载配置
            MCPConfig config = configLoader.loadConfig();

            // 验证配置有效性
            if (configLoader.validateConfig(config)) {
                log.info("✅ MCP配置加载成功，共加载 {} 个服务器配置", config.getMcpServers().size());
            } else {
                log.warn("⚠ MCP配置验证失败，使用默认配置");
                return new MCPConfig();
            }

            return config;
        } catch (Exception e) {
            // 加载配置失败时输出错误日志，返回默认配置
            log.error("⚠ 加载 mcp-servers.json 配置文件失败，使用默认配置: {}", e.getMessage());
            return new MCPConfig();
        }
    }

    /**
     * 从配置文件获取预定义工具的配置
     * 优先使用配置文件，如果没有则使用默认配置
     * 支持简化策略配置，为简单场景提供更简洁的配置方式
     * （方法功能说明）
     */
    private Map<String, List<String>> getPredefinedToolConfig(String toolName) {
        // 存储工具配置（command: 启动命令列表，args: 参数列表）
        Map<String, List<String>> config = new ConcurrentHashMap<>();

        // 优先从类型安全的配置文件获取配置
        MCPServerConfig serverConfig = mcpConfig.getServerConfig(toolName);
        if (serverConfig != null) {
            log.info("从配置文件获取 {} 工具配置", toolName);
            // 获取配置文件中该工具的详细配置
            String command = serverConfig.getCommand();
            List<String> args = serverConfig.getArgs();

            // 存入配置Map
            config.put("command", List.of(command));
            config.put("args", args);
            return config;
        }

        // 配置文件中没有时，使用默认配置
        log.debug("配置文件中未找到 {} 配置，使用默认配置", toolName);

        // 统一转为小写并去除空格，避免匹配错误
        String lowerToolName = toolName.toLowerCase().trim();
        // 根据工具名称生成默认配置
        switch (lowerToolName) {
            case "github-search":
            case "github":
                config.put("command", List.of("npx")); // 启动命令为npx
                config.put("args", Arrays.asList( // 参数列表
                        "-y", // 自动确认安装依赖
                        "@modelcontextprotocol/server-github", // GitHub的MCP服务器包
                        "--token",
                        "your_github_token_here" // GitHub令牌占位符
                ));
                break;

            case "file-system":
            case "filesystem":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-filesystem", // 文件系统的MCP服务器包
                        System.getProperty("user.home") // 用户主目录作为参数
                ));
                break;

            case "sql-query":
            case "postgres":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-postgres", // PostgreSQL的MCP服务器包
                        "--connectionString",
                        "postgresql://user:pass@localhost:5432/db" // 数据库连接字符串占位符
                ));
                break;

            case "sqlite":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-sqlite", // SQLite的MCP服务器包
                        "--database",
                        "./data.db" // 数据库文件路径
                ));
                break;

            case "web-search":
            case "brave-search":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-brave-search", // Brave搜索的MCP服务器包
                        "--apiKey",
                        "your_brave_api_key" // API密钥占位符
                ));
                break;

            case "calculator":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-calculator" // 计算器的MCP服务器包
                ));
                break;

            case "weather":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@coding-squirrel/mcp-weather-server", // 天气服务的MCP服务器包
                        "--apiKey",
                        "your_weather_api_key" // 天气API密钥占位符
                ));
                break;

            case "memory":
                config.put("command", List.of("npx"));
                config.put("args", Arrays.asList(
                        "-y",
                        "@modelcontextprotocol/server-memory" // 内存服务的MCP服务器包
                ));
                break;

            // 未知工具名称时返回null
            default:
                return null;
        }

        return config;
    }

    // 获取预定义工具名称列表
    public List<String> getPredefinedToolNames() {
        return Arrays.asList(
                "github-search", "file-system", "sql-query", "sqlite",
                "web-search", "calculator", "weather", "memory");
    }

    /**
     * 连接预定义的MCP工具
     * 
     * @param toolNames 要连接的工具名称列表
     * @return 连接成功的工具列表
     */
    public List<AITool> connectPredefinedTools(List<String> toolNames) {
        // 存储连接成功的工具
        List<AITool> connectedTools = new ArrayList<>();

        // 遍历要连接的工具名称
        for (String toolName : toolNames) {
            String trimmedName = toolName.trim(); // 去除空格
            // 获取该工具的配置
            Map<String, List<String>> config = getPredefinedToolConfig(trimmedName);

            if (config != null) {
                // 生成服务器名称（前缀+工具名，确保唯一性）
                String serverName = "predefined-" + trimmedName;
                // 提取命令和参数
                String command = config.get("command").get(0);
                List<String> args = config.get("args");

                log.info("正在连接预定义工具: {} (命令: {}, 参数: {})", trimmedName, command, args);

                // 调用MCPService连接服务器并获取工具
                List<AITool> tools = mcpService.connectToServer(serverName, command, args);
                if (!tools.isEmpty()) {
                    // 连接成功，添加到列表并记录服务器信息
                    connectedTools.addAll(tools);
                    dynamicServers.put(serverName, command);
                    log.info("✅ 成功连接预定义工具: {} ({} 个工具)", trimmedName, tools.size());
                } else {
                    log.warn("⚠️ 连接预定义工具失败: {}", trimmedName);
                }
            } else {
                log.warn("⚠️ 未知的预定义工具: {}", trimmedName);
            }
        }

        return connectedTools;
    }

    /**
     * 连接自定义MCP服务器
     * 
     * @param serverName 服务器名称
     * @param command    启动命令
     * @param args       参数列表
     * @return 连接成功的工具列表
     */
    public List<AITool> connectCustomServer(String serverName, String command, List<String> args) {
        // 调用MCPService连接自定义服务器
        List<AITool> tools = mcpService.connectToServer(serverName, command, args);
        // 连接成功则记录服务器信息
        if (!tools.isEmpty()) {
            dynamicServers.put(serverName, command);
        }
        return tools;
    }

    /**
     * 断开与MCP服务器的连接
     * 
     * @param serverName 服务器名称
     */
    public void disconnectServer(String serverName) {
        // 调用MCPService断开连接
        mcpService.disconnectServer(serverName);
        // 从动态服务器列表中移除
        dynamicServers.remove(serverName);
    }

    /**
     * 获取已连接的MCP服务器列表
     * 
     * @return 服务器名称与启动命令的映射
     */
    public Map<String, String> getConnectedServers() {
        // 返回一个新的ConcurrentHashMap，避免外部修改内部状态
        return new ConcurrentHashMap<>(dynamicServers);
    }

    // 关闭所有MCP连接
    public void shutdown() {
        // 遍历所有已连接的服务器并断开连接
        new ArrayList<>(dynamicServers.keySet()).forEach(this::disconnectServer);
    }

    /**
     * 获取所有已连接的MCP工具
     * 
     * @return 已连接的工具列表
     */
    public List<AITool> getAllConnectedTools() {
        List<AITool> allTools = new ArrayList<>();
        // 遍历所有服务器，收集工具
        for (String serverName : dynamicServers.keySet()) {
            allTools.addAll(mcpService.getServerTools(serverName));
        }
        return allTools;
    }
}