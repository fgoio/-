package com.yupi.yuaiagent.tools.tool;

import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 终端操作工具
 */
public class TerminalOperationTool implements AITool {

    @Override
    public String getToolName() {
        return "TerminalOperationTool";
    }

    @Override
    public String getToolDescription() {
        return "执行终端命令的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.TERMINAL;
    }

    @Tool(description = "Execute a command in the terminal")
    public ToolResult executeTerminalCommand(@ToolParam(description = "Command to execute in the terminal") String command) {
        long startTime = System.currentTimeMillis();
        StringBuilder output = new StringBuilder();
        try {
            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", command);
//            Process process = Runtime.getRuntime().exec(command);
            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            int exitCode = process.waitFor();
            long endTime = System.currentTimeMillis();
            if (exitCode != 0) {
                output.append("Command execution failed with exit code: ").append(exitCode);
                return ToolResult.success(output.toString(), endTime - startTime, getToolName());
            }
            return ToolResult.success(output.toString(), endTime - startTime, getToolName());
        } catch (IOException | InterruptedException e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error executing command: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
