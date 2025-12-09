package com.yupi.yuaiagent.tools;

import com.yupi.yuaiagent.tools.model.ToolResult;
import com.yupi.yuaiagent.tools.tool.FileOperationTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "编程导航.txt";
        ToolResult result = fileOperationTool.readFile(fileName);
        Assertions.assertNotNull(result);
        Assertions.assertEquals("success", result.getStatus());
        Assertions.assertNotNull(result.getOutput());
        // 打印结果
        System.out.println("readFile测试结果:");
        System.out.println("状态: " + result.getStatus());
        System.out.println("输出: " + result.getOutput());
        System.out.println("执行时间: " + result.getExecutionTime() + "ms");
        System.out.println("工具名称: " + result.getToolName());
        System.out.println("----------------------------");
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "编程导航.txt";
        String content = "https://www.codefather.cn 程序员编程学习交流社区";
        ToolResult result = fileOperationTool.writeFile(fileName, content);
        Assertions.assertNotNull(result);
        Assertions.assertEquals("success", result.getStatus());
        Assertions.assertNotNull(result.getOutput());
        // 打印结果
        System.out.println("writeFile测试结果:");
        System.out.println("状态: " + result.getStatus());
        System.out.println("输出: " + result.getOutput());
        System.out.println("执行时间: " + result.getExecutionTime() + "ms");
        System.out.println("工具名称: " + result.getToolName());
        System.out.println("----------------------------");
    }
}
