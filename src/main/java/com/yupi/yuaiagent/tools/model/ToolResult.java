package com.yupi.yuaiagent.tools.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具执行结果，统一所有工具的返回格式
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToolResult {
    
    /**
     * 执行状态：success 或 error
     */
    private String status;
    
    /**
     * 执行结果输出
     */
    private String output;
    
    /**
     * 执行时间（毫秒）
     */
    private long executionTime;
    
    /**
     * 错误信息（仅在 status 为 error 时有效）
     */
    private String error;
    
    /**
     * 工具名称
     */
    private String toolName;
    
    /**
     * 创建成功结果
     * @param output 执行结果
     * @param executionTime 执行时间
     * @param toolName 工具名称
     * @return 工具执行结果
     */
    public static ToolResult success(String output, long executionTime, String toolName) {
        return new ToolResult("success", output, executionTime, null, toolName);
    }
    
    /**
     * 创建错误结果
     * @param error 错误信息
     * @param executionTime 执行时间
     * @param toolName 工具名称
     * @return 工具执行结果
     */
    public static ToolResult error(String error, long executionTime, String toolName) {
        return new ToolResult("error", null, executionTime, error, toolName);
    }
    
    /**
     * 检查是否成功
     * @return 是否成功
     */
    public boolean isSuccess() {
        return "success".equals(status);
    }
    
    /**
     * 检查是否失败
     * @return 是否失败
     */
    public boolean isError() {
        return "error".equals(status);
    }
}
