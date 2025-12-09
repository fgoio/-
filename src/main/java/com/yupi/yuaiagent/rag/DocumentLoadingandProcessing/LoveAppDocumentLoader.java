package com.yupi.yuaiagent.rag.DocumentLoadingandProcessing;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document; // Spring AI 封装的文档对象（存储文本+元数据）
import org.springframework.ai.reader.markdown.MarkdownDocumentReader; // Markdown 文档读取器
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig; // Markdown 读取配置
import org.springframework.core.io.Resource; // Spring 资源抽象（适配文件/类路径等资源）
import org.springframework.core.io.support.ResourcePatternResolver; // 资源路径解析器（支持通配符匹配）
import org.springframework.stereotype.Component; // 注册为Spring Bean

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 求职辅导大师应用的文档加载器
 * 核心作用：加载项目中指定目录下的Markdown文档，解析为Spring AI的Document对象（带元数据），供RAG知识库使用
 * RAG场景中：加载的文档会被向量化存入向量库，AI回答时会检索这些文档的内容增强回答准确性
 */
@Component // 注入Spring容器，可被其他组件（如向量库初始化类）注入使用
@Slf4j // 日志注解（Lombok）
public class LoveAppDocumentLoader {

    // Spring提供的资源解析器（自动注入），支持通配符（如classpath:document/*.md）匹配多个资源
    private final ResourcePatternResolver resourcePatternResolver;

    /**
     * 构造器注入ResourcePatternResolver
     * Spring会自动注入默认实现（PathMatchingResourcePatternResolver），无需手动配置
     * @param resourcePatternResolver 资源路径解析器（处理类路径/文件路径的通配符匹配）
     */
    public LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    /**
     * 核心方法：加载classpath:document/目录下的所有Markdown文档
     * 解析为Spring AI的Document对象列表（包含文档内容+自定义元数据）
     * @return 解析后的Document列表（供向量库导入使用）
     */
    public List<Document> loadMarkdowns() {
        // 存储所有解析后的文档对象
        List<Document> allDocuments = new ArrayList<>();
        try {
            // 1. 解析类路径下document目录下的所有.md文件（支持通配符*）
            // Resource：Spring对文件/网络资源的统一抽象，屏蔽不同资源类型的差异
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");

            // 2. 遍历每个Markdown文件，逐个解析
            for (Resource resource : resources) {
                // 获取文件名（如：求职辅导知识库 - 简历优化篇.md）
                String filename = resource.getFilename();
                if (filename == null) { // 防御性判断：避免文件名null导致后续报错
                    continue;
                }

                // 3. 从文件名提取"类别标签"（核心业务逻辑）
                // 假设文件名格式为：求职辅导知识库 - xxx篇.md
                // 提取"xxx篇"作为类别标签
                String category = filename.replace("求职辅导知识库 - ", "").replace(".md", "");

                // 4. 配置Markdown文档读取规则（自定义解析行为）
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        // 按水平分隔线（---）分割文档：一个.md文件按---拆分为多个Document对象
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false) // 不包含代码块（避免知识库混入无关代码）
                        .withIncludeBlockquote(false) // 不包含引用块（> 开头的内容）
                        .withAdditionalMetadata("filename", filename) // 给文档添加元数据：文件名
                        .withAdditionalMetadata("category", category) // 给文档添加元数据：类别（简历优化篇/面试技巧篇等）
                        .build();

                // 5. 创建Markdown读取器，按配置解析当前文件
                MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);

                // 6. 读取并解析文档，添加到总列表（get()方法返回解析后的Document列表）
                allDocuments.addAll(markdownDocumentReader.get());
            }
        } catch (IOException e) {
            // 捕获文件读取/解析异常，打印错误日志（不抛异常，保证程序继续执行）
            log.error("Markdown 文档加载失败", e);
        }
        // 7. 返回所有解析后的文档（供后续向量库导入使用）
        return allDocuments;
    }
}