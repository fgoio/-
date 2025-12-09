package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.PDFGenerationTool;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "编程导航原创项目.pdf";
        String content = "编程导航原创项目 https://www.codefather.cn";
        ToolResult result = tool.generatePDF(fileName, content);
        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertNotNull(result.getOutput());
    }
}