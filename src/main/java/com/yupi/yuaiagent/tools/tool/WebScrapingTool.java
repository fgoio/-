package com.yupi.yuaiagent.tools.tool;

import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 网页抓取工具
 */
public class WebScrapingTool implements AITool {

    @Override
    public String getToolName() {
        return "WebScrapingTool";
    }

    @Override
    public String getToolDescription() {
        return "抓取网页内容的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.NETWORK;
    }

    @Tool(description = "Scrape the content of a web page")
    public ToolResult scrapeWebPage(@ToolParam(description = "URL of the web page to scrape") String url) {
        long startTime = System.currentTimeMillis();
        try {
            Document document = Jsoup.connect(url).get();
            long endTime = System.currentTimeMillis();
            return ToolResult.success(document.html(), endTime - startTime, getToolName());
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error scraping web page: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
