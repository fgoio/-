package com.yupi.yuaiagent.tools.tool;

import cn.hutool.core.io.FileUtil;
import com.yupi.yuaiagent.constant.FileConstant;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类（提供文件读写功能）
 */
public class FileOperationTool implements AITool {

    private final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";

    @Override
    public String getToolName() {
        return "FileOperationTool";
    }

    @Override
    public String getToolDescription() {
        return "提供文件读写功能的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.FILE;
    }

    @Tool(description = "Read content from a file")
    public ToolResult readFile(@ToolParam(description = "Name of a file to read") String fileName) {
        long startTime = System.currentTimeMillis();
        String filePath = FILE_DIR + "/" + fileName;
        try {
            String result = FileUtil.readUtf8String(filePath);
            long endTime = System.currentTimeMillis();
            return ToolResult.success(result, endTime - startTime, getToolName());
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error reading file: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }

    @Tool(description = "Write content to a file")
    public ToolResult writeFile(@ToolParam(description = "Name of the file to write") String fileName,
            @ToolParam(description = "Content to write to the file") String content) {
        long startTime = System.currentTimeMillis();
        String filePath = FILE_DIR + "/" + fileName;

        try {
            // 创建目录
            FileUtil.mkdir(FILE_DIR);
            FileUtil.writeUtf8String(content, filePath);
            long endTime = System.currentTimeMillis();
            return ToolResult.success("File written successfully to: " + filePath, endTime - startTime, getToolName());
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error writing to file: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
