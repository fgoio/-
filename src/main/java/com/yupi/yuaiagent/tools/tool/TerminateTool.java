package com.yupi.yuaiagent.tools.tool;

import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;

/**
 * 终止工具（作用是让自主规划智能体能够合理地中断）
 */
public class TerminateTool implements AITool {

    @Override
    public String getToolName() {
        return "TerminateTool";
    }

    @Override
    public String getToolDescription() {
        return "终止智能体交互的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.OTHER;
    }

    @Tool(description = """
            Terminate the interaction when the request is met OR if the assistant cannot proceed further with the task.
            "When you have finished all the tasks, call this tool to end the work.
            """)
    public ToolResult doTerminate() {
        long startTime = System.currentTimeMillis();
        long endTime = System.currentTimeMillis();
        return ToolResult.success("任务结束", endTime - startTime, getToolName());
    }
}
