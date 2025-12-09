package com.yupi.yuaiagent.controller;

import com.yupi.yuaiagent.mcp.MCPManager;
import com.yupi.yuaiagent.tools.tool.AITool;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MCP控制器，提供REST API接口来管理和使用MCP工具
 */
@RestController
@RequestMapping("/api/mcp")
@Tag(name = "MCP 管理接口", description = "管理和使用 MCP (Model Context Protocol) 工具")
@Slf4j
public class MCPController {

    @Autowired
    private MCPManager mcpManager;

    /**
     * 获取预定义的MCP工具列表
     * @return 预定义工具名称列表
     */
    @Operation(summary = "获取预定义的MCP工具列表")
    @GetMapping("/predefined-tools")
    public List<String> getPredefinedTools() {
        log.debug("获取预定义MCP工具列表");
        return mcpManager.getPredefinedToolNames();
    }

    /**
     * 连接到预定义的MCP工具
     * @param toolNames 要连接的工具名称列表
     * @return 连接成功的工具列表
     */
    @Operation(summary = "连接到预定义的MCP工具")
    @PostMapping("/connect/predefined")
    public List<AITool> connectPredefinedTools(@RequestBody List<String> toolNames) {
        log.debug("连接预定义MCP工具: {}", toolNames);
        return mcpManager.connectPredefinedTools(toolNames);
    }

    /**
     * 连接到自定义MCP服务器
     * @param request 包含服务器名称、命令和参数的请求体
     * @return 连接成功的工具列表
     */
    @Operation(summary = "连接到自定义MCP服务器")
    @PostMapping("/connect/custom")
    public List<AITool> connectCustomServer(@RequestBody Map<String, Object> request) {
        log.debug("连接自定义MCP服务器: {}", request);
        
        String serverName = (String) request.get("serverName");
        String command = (String) request.get("command");
        List<String> args = (List<String>) request.get("args");
        
        if (serverName == null || command == null || args == null) {
            throw new IllegalArgumentException("serverName、command和args参数不能为空");
        }
        
        return mcpManager.connectCustomServer(serverName, command, args);
    }

    /**
     * 获取已连接的MCP服务器列表
     * @return 已连接服务器的名称和命令映射
     */
    @Operation(summary = "获取已连接的MCP服务器列表")
    @GetMapping("/connected-servers")
    public Map<String, String> getConnectedServers() {
        log.debug("获取已连接的MCP服务器列表");
        return mcpManager.getConnectedServers();
    }

    /**
     * 获取已连接的所有MCP工具
     * @return 已连接的工具列表
     */
    @Operation(summary = "获取已连接的所有MCP工具")
    @GetMapping("/connected-tools")
    public List<AITool> getConnectedTools() {
        log.debug("获取已连接的所有MCP工具");
        return mcpManager.getAllConnectedTools();
    }

    /**
     * 断开与MCP服务器的连接
     * @param serverName 要断开连接的服务器名称
     */
    @Operation(summary = "断开与MCP服务器的连接")
    @DeleteMapping("/disconnect/{serverName}")
    public void disconnectServer(@PathVariable String serverName) {
        log.debug("断开MCP服务器连接: {}", serverName);
        mcpManager.disconnectServer(serverName);
    }

    /**
     * 关闭所有MCP连接
     */
    @Operation(summary = "关闭所有MCP连接")
    @DeleteMapping("/shutdown")
    public void shutdownAll() {
        log.debug("关闭所有MCP连接");
        mcpManager.shutdown();
    }
}