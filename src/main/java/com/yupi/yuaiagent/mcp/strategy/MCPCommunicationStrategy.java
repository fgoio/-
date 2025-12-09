package com.yupi.yuaiagent.mcp.strategy;

import com.yupi.yuaiagent.mcp.model.MCPRequest;
import com.yupi.yuaiagent.mcp.model.MCPResponse;
import com.yupi.yuaiagent.mcp.model.MCPTool;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * MCP通信策略接口，定义与MCP服务器通信的核心方法
 * 策略模式的核心接口，支持不同的通信方式（如STDIO、SSE等）
 */
public interface MCPCommunicationStrategy {
    
    /**
     * 连接到MCP服务器
     * 
     * @param command 命令
     * @param args 命令参数
     * @return 是否连接成功
     */
    boolean connect(String command, List<String> args) throws IOException;
    
    /**
     * 断开与MCP服务器的连接
     */
    void disconnect() throws IOException;
    
    /**
     * 发送MCP请求并获取响应
     * 
     * @param request MCP请求
     * @return MCP响应
     */
    MCPResponse sendRequest(MCPRequest request) throws IOException;
    
    /**
     * 读取MCP服务器响应
     * 
     * @param timeoutMs 超时时间（毫秒）
     * @return MCP响应
     */
    MCPResponse readResponse(long timeoutMs) throws IOException;
    
    /**
     * 获取可用的MCP工具列表
     * 
     * @return 可用工具列表
     */
    List<MCPTool> getAvailableTools();
    
    /**
     * 协议初始化
     * 
     * @return 是否初始化成功
     */
    boolean initializeProtocol() throws IOException;
    
    /**
     * 列出可用工具
     */
    void listTools() throws IOException;
    
    /**
     * 检查连接状态
     * 
     * @return 是否已连接
     */
    boolean isConnected();
}