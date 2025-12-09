package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.TerminalOperationTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TerminalOperationToolTest {

    @Test
    void executeTerminalCommand() {
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        String command = "dir";
        ToolResult result = terminalOperationTool.executeTerminalCommand(command);
        Assertions.assertNotNull(result);
        Assertions.assertEquals("success", result.getStatus());
        Assertions.assertNotNull(result.getOutput());
    }
}
