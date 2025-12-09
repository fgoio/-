package com.yupi.yuaiagent.tools.model;

/**
 * 工具分类枚举
 */
public enum ToolCategory {
    /**
     * 文件操作工具
     */
    FILE("file"),
    
    /**
     * 网络相关工具
     */
    NETWORK("network"),
    
    /**
     * 终端操作工具
     */
    TERMINAL("terminal"),
    
    /**
     * 文档处理工具
     */
    DOCUMENT("document"),
    
    /**
     * 代码执行工具
     */
    CODE("code"),
    
    /**
     * 搜索工具
     */
    SEARCH("search"),
    
    /**
     * 其他工具
     */
    OTHER("other"),
    
    /**
     * MCP工具
     */
    MCP("mcp");

    
    private final String value;
    
    ToolCategory(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString() {
        return value;
    }
}
