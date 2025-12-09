package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.mcp.MCPToolRegistration;
import com.yupi.yuaiagent.tools.tool.AITool;
import com.yupi.yuaiagent.tools.tool.FileOperationTool;
import com.yupi.yuaiagent.tools.tool.PDFGenerationTool;
import com.yupi.yuaiagent.tools.tool.ResourceDownloadTool;
import com.yupi.yuaiagent.tools.tool.TerminalOperationTool;
import com.yupi.yuaiagent.tools.tool.TerminateTool;
import com.yupi.yuaiagent.tools.tool.WeatherQueryTool;
import com.yupi.yuaiagent.tools.tool.WebScrapingTool;
import com.yupi.yuaiagent.tools.tool.WebSearchTool;
import com.yupi.yuaiagent.tools.wrapper.ToolWrapper;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 集中的工具注册类
 * - 创建和管理所有工具实例
 * - 注册工具到 Spring AI 框架
 * - 生成工具包装列表，用于统一管理工具的元信息
 */
@Configuration
public class ToolRegistration {

    @Value("${search-api.api-key}")
    private String searchApiKey;

    @Autowired
    private MCPToolRegistration mcpToolRegistration;

    @Bean
    public ToolCallback[] allTools() {
        // 创建工具列表
        List<Object> toolList = new ArrayList<>();

        // 创建并添加文件操作工具
        FileOperationTool fileOperationTool = new FileOperationTool();
        toolList.add(fileOperationTool);

        // 创建并添加网页搜索工具
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        toolList.add(webSearchTool);

        // 创建并添加网页抓取工具
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        toolList.add(webScrapingTool);

        // 创建并添加资源下载工具
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
        toolList.add(resourceDownloadTool);

        // 创建并添加终端操作工具
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        toolList.add(terminalOperationTool);

        // 创建并添加PDF生成工具
        PDFGenerationTool pdfGenerationTool = new PDFGenerationTool();
        toolList.add(pdfGenerationTool);

        // 创建并添加终止工具
        TerminateTool terminateTool = new TerminateTool();
        toolList.add(terminateTool);

        // 创建并添加天气查询工具
        WeatherQueryTool weatherQueryTool = new WeatherQueryTool();
        toolList.add(weatherQueryTool);

        // 注册并添加MCP工具（MCP工具需要通过API手动连接）
        List<AITool> mcpTools = mcpToolRegistration.registerMCPTools();
        for (AITool mcpTool : mcpTools) {
            toolList.add(mcpTool);
        }

        // 将工具列表转换为 ToolCallback 数组
        return ToolCallbacks.from(toolList.toArray());
    }

    /**
     * 创建工具包装列表，用于统一管理工具的元信息
     * 
     * @return 工具包装列表
     */
    @Bean
    public List<ToolWrapper> toolWrappers() {
        List<ToolWrapper> toolWrappers = new ArrayList<>();

        // 添加文件操作工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new FileOperationTool()));

        // 添加网页搜索工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new WebSearchTool(searchApiKey)));

        // 添加网页抓取工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new WebScrapingTool()));

        // 添加资源下载工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new ResourceDownloadTool()));

        // 添加终端操作工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new TerminalOperationTool()));

        // 添加PDF生成工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new PDFGenerationTool()));

        // 添加终止工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new TerminateTool()));

        // 添加天气查询工具包装
        toolWrappers.add(ToolWrapper.fromAITool(new WeatherQueryTool()));

        // 添加MCP工具包装
        List<ToolWrapper> mcpToolWrappers = mcpToolRegistration.getMCPToolWrappers();
        toolWrappers.addAll(mcpToolWrappers);

        return toolWrappers;
    }
}
