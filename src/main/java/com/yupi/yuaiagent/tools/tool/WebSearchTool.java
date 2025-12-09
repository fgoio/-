package com.yupi.yuaiagent.tools.tool;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网页搜索工具
 */
public class WebSearchTool implements AITool {

    // SearchAPI 的搜索接口地址
    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    private final String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String getToolName() {
        return "WebSearchTool";
    }

    @Override
    public String getToolDescription() {
        return "从百度搜索引擎搜索信息的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.SEARCH;
    }

    @Tool(description = "Search for information from Baidu Search Engine")
    public ToolResult searchWeb(
            @ToolParam(description = "Search query keyword") String query) {
        long startTime = System.currentTimeMillis();
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("q", query);
        paramMap.put("api_key", apiKey);
        paramMap.put("engine", "baidu");
        try {
            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
            // 取出返回结果的前 5 条
            JSONObject jsonObject = JSONUtil.parseObj(response);
            // 提取 organic_results 部分
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            List<Object> objects = organicResults.subList(0, 5);
            // 拼接搜索结果为字符串
            String result = objects.stream().map(obj -> {
                JSONObject tmpJSONObject = (JSONObject) obj;
                return tmpJSONObject.toString();
            }).collect(Collectors.joining(","));
            long endTime = System.currentTimeMillis();
            return ToolResult.success(result, endTime - startTime, getToolName());
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error searching Baidu: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
