package com.yupi.yuaiagent.rag.DocumentLoadingandProcessing;

import org.springframework.ai.document.Document; // Spring AI 文档对象
import org.springframework.ai.transformer.splitter.TokenTextSplitter; // Token 文本切分器
import org.springframework.stereotype.Component; // 注册为 Spring Bean

import java.util.List; // 列表集合

/**
 * 自定义基于 Token 的切词器
 * 核心作用：将长文档按 Token 数量分割为短片段，适合向量化和检索
 */
@Component
public// 注入 Spring 容器，可被其他组件注入使用
class MyTokenTextSplitter {
    /**
     * 默认文档切分方法
     * 使用 TokenTextSplitter 默认配置进行文档切分
     * 
     * @param documents 待切分的文档列表
     * @return 切分后的文档列表
     */
    public List<Document> splitDocuments(List<Document> documents) {
        // 创建默认配置的 TokenTextSplitter 实例
        TokenTextSplitter splitter = new TokenTextSplitter();
        // 执行文档切分，返回切分后的文档列表
        return splitter.apply(documents);
    }

    /**
     * 自定义文档切分方法
     * 使用指定的 Token 数量配置进行文档切分
     * 
     * @param documents 待切分的文档列表
     * @return 切分后的文档列表
     */
    public List<Document> splitCustomized(List<Document> documents) {
        // 创建自定义配置的 TokenTextSplitter 实例
        // 参数含义：
        // - chunkSize: 每个片段的最大 Token 数（200）
        // - chunkOverlap: 片段间的重叠 Token 数（100）
        // - chunkNum: 保留的最大片段数（10）
        // - maxChunkSize: 单个文档的最大 Token 数（5000）
        // - trimChunk: 是否修剪片段前后空格（true）
        TokenTextSplitter splitter = new TokenTextSplitter(200, 100, 10, 5000, true);
        // 执行文档切分，返回切分后的文档列表
        return splitter.apply(documents);
    }
}
