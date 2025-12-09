package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.WebSearchTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class WebSearchToolTest {

    @Value("${search-api.api-key}")
    private String searchApiKey;

    @Test
    void searchWeb() {
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        String query = "程序员鱼皮编程导航 codefather.cn";
        ToolResult result = webSearchTool.searchWeb(query);
        Assertions.assertNotNull(result);
        Assertions.assertEquals("success", result.getStatus());
        Assertions.assertNotNull(result.getOutput());
    }
}
