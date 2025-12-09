package com.yupi.yuaiagent.tools.tool;



import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 天气查询工具
 * 输入城市名，返回 Mock 的天气信息
 */
public class WeatherQueryTool implements AITool {
    @Override
    public String getToolName() {
        return "WeatherQueryTool";
    }

    @Override
    public String getToolDescription() {
        return "输入城市名，返回 Mock 的天气信息";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.OTHER;
    }

    @Tool(description = "输入城市名，返回 Mock 的天气信息")
    public ToolResult queryWeather(
            @ToolParam(description = "城市名称") String city) {
        long startTime = System.currentTimeMillis();
        // Mock 天气数据
        String weatherData = "城市: " + city + "\n天气: 晴\n温度: 25℃\n湿度: 45%\n风向: 南风\n风力: 3级";
        long endTime = System.currentTimeMillis();
        return ToolResult.success(weatherData, endTime - startTime, getToolName());
    }
}
