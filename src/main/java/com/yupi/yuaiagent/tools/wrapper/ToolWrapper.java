package com.yupi.yuaiagent.tools.wrapper;

import com.yupi.yuaiagent.tools.tool.AITool;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具包装类，用于统一管理工具的实例和配置
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToolWrapper {
    
    /**
     * 工具实例
     */
    private Object toolInstance;
    
    /**
     * 工具名称
     */
    private String toolName;
    
    /**
     * 工具描述
     */
    private String toolDescription;
    
    /**
     * 工具是否启用
     */
    private boolean enabled = true;
    
    /**
     * 从 AITool 接口实现创建工具包装类
     * @param tool AITool 实现类
     * @return 工具包装类
     */
    public static ToolWrapper fromAITool(AITool tool) {
        return new ToolWrapper(
                tool,
                tool.getToolName(),
                tool.getToolDescription(),
                true
        );
    }
    
    /**
     * 从普通对象创建工具包装类
     * @param toolInstance 工具实例
     * @param toolName 工具名称
     * @param toolDescription 工具描述
     * @return 工具包装类
     */
    public static ToolWrapper fromObject(Object toolInstance, String toolName, String toolDescription) {
        return new ToolWrapper(
                toolInstance,
                toolName,
                toolDescription,
                true
        );
    }
}
