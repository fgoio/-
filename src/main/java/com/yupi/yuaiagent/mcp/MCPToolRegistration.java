package com.yupi.yuaiagent.mcp;

import com.yupi.yuaiagent.tools.tool.AITool;
import com.yupi.yuaiagent.tools.wrapper.ToolWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP工具注册器，负责管理和注册MCP工具到AI框架
 */
@Configuration
@Slf4j
public class MCPToolRegistration {

    @Autowired
    private MCPManager mcpManager;

    /**
     * 注册MCP工具，不自动连接外部命令
     * 
     * @return 空列表，MCP工具需要手动通过API连接
     */
    public List<AITool> registerMCPTools() {
        // 不再自动连接外部工具，只返回空列表
        // MCP工具需要通过API手动连接
        log.info("MCP工具注册完成，需要通过API手动连接");
        return new ArrayList<>();
    }



    /**
     * 将MCP工具转换为ToolWrapper列表
     * 
     * @return ToolWrapper列表
     */
    public List<ToolWrapper> getMCPToolWrappers() {
        List<ToolWrapper> wrappers = new ArrayList<>();
        List<AITool> mcpTools = getAllConnectedMCPTools();

        for (AITool tool : mcpTools) {
            wrappers.add(ToolWrapper.fromAITool(tool));
        }

        return wrappers;
    }

    /**
     * 获取所有已连接的MCP工具
     * 
     * @return 已连接的MCP工具列表
     */
    public List<AITool> getAllConnectedMCPTools() {
        return mcpManager.getAllConnectedTools();
    }
}