package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.ResourceDownloadTool;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ResourceDownloadToolTest {

    @Test
    public void testDownloadResource() {
        ResourceDownloadTool tool = new ResourceDownloadTool();
        String url = "https://www.codefather.cn/logo.png";
        String fileName = "logo.png";
        ToolResult result = tool.downloadResource(url, fileName);
        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertNotNull(result.getOutput());
    }
}