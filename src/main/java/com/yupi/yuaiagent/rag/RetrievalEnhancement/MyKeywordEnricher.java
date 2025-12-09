package com.yupi.yuaiagent.rag.RetrievalEnhancement;

import jakarta.annotation.Resource; // 依赖注入注解
import org.springframework.ai.chat.model.ChatModel; // Spring AI 聊天模型
import org.springframework.ai.document.Document; // Spring AI 文档对象
import org.springframework.ai.model.transformer.KeywordMetadataEnricher; // 关键词元信息增强器
import org.springframework.stereotype.Component; // 注册为 Spring Bean

import java.util.List; // 列表集合

/**
 * 基于 AI 的文档元信息增强器
 * 核心作用：使用大模型为文档自动生成关键词，增强文档的检索能力和相关性
 */
@Component // 注入 Spring 容器，可被其他组件注入使用
public class MyKeywordEnricher {

    @Resource // 注入大模型实例（使用阿里云通义千问）
    private ChatModel dashscopeChatModel;

    /**
     * 为文档列表添加关键词元信息
     * 
     * @param documents 待增强的文档列表
     * @return 增强后的文档列表（包含自动生成的关键词元信息）
     */
    public List<Document> enrichDocuments(List<Document> documents) {
        // 创建关键词元信息增强器实例
        // 参数含义：
        // - chatModel: 用于生成关键词的大模型
        // - maxKeywordsPerDocument: 每个文档生成的最大关键词数量（5个）
        KeywordMetadataEnricher keywordMetadataEnricher = new KeywordMetadataEnricher(dashscopeChatModel, 5);

        // 执行文档关键词增强，返回增强后的文档列表
        return keywordMetadataEnricher.apply(documents);
    }
}
