package com.yupi.yuaiagent.controller;

import com.yupi.yuaiagent.mcp.MCPManager;
import com.yupi.yuaiagent.tools.tool.AITool;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(MCPController.class)
class MCPControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MCPManager mcpManager;

    @Test
    void getPredefinedTools() throws Exception {
        // 模拟数据
        List<String> predefinedTools = Arrays.asList("calculator", "weather", "github-search");
        when(mcpManager.getPredefinedToolNames()).thenReturn(predefinedTools);

        // 执行请求并验证结果
        mockMvc.perform(get("/api/mcp/predefined-tools")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0]").value("calculator"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[1]").value("weather"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[2]").value("github-search"));
    }

    @Test
    void getConnectedServers() throws Exception {
        // 模拟数据
        HashMap<String, String> connectedServers = new HashMap<>();
        connectedServers.put("predefined-calculator", "npx");
        when(mcpManager.getConnectedServers()).thenReturn(connectedServers);

        // 执行请求并验证结果
        mockMvc.perform(get("/api/mcp/connected-servers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.['predefined-calculator']").value("npx"));
    }

    @Test
    void getConnectedTools() throws Exception {
        // 模拟数据
        when(mcpManager.getAllConnectedTools()).thenReturn(Collections.emptyList());

        // 执行请求并验证结果
        mockMvc.perform(get("/api/mcp/connected-tools")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(0));
    }
}