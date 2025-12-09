package com.yupi.yuaiagent.tools.tool;

import com.yupi.yuaiagent.tools.model.ToolCategory;

/**
 * AI 工具接口，定义工具的基本行为
 */
public interface AITool {

    /**
     * 获取工具名称
     * 
     * @return 工具名称
     */
    String getToolName();

    /**
     * 获取工具描述
     * 
     * @return 工具描述
     */
    String getToolDescription();

    /**
     * 获取工具分类
     * 
     * @return 工具分类
     */
    ToolCategory getToolCategory();

    /**
     * 检查工具是否启用
     * 
     * @return 工具是否启用
     */
    default boolean isEnabled() {
        return true;
    }
}
