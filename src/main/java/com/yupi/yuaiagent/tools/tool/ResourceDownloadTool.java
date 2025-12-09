package com.yupi.yuaiagent.tools.tool;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.yupi.yuaiagent.constant.FileConstant;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;

/**
 * 资源下载工具
 */
public class ResourceDownloadTool implements AITool {

    @Override
    public String getToolName() {
        return "ResourceDownloadTool";
    }

    @Override
    public String getToolDescription() {
        return "从指定URL下载资源的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.NETWORK;
    }

    @Tool(description = "Download a resource from a given URL")
    public ToolResult downloadResource(@ToolParam(description = "URL of the resource to download") String url, @ToolParam(description = "Name of the file to save the downloaded resource") String fileName) {
        long startTime = System.currentTimeMillis();
        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
        String filePath = fileDir + "/" + fileName;
        try {
            // 创建目录
            FileUtil.mkdir(fileDir);
            // 使用 Hutool 的 downloadFile 方法下载资源
            HttpUtil.downloadFile(url, new File(filePath));
            long endTime = System.currentTimeMillis();
            return ToolResult.success("Resource downloaded successfully to: " + filePath, endTime - startTime, getToolName());
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error downloading resource: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
