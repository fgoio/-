package com.yupi.yuaiagent.rag.config;

import com.yupi.yuaiagent.rag.DocumentLoadingandProcessing.LoveAppDocumentLoader;
import com.yupi.yuaiagent.rag.DocumentLoadingandProcessing.MyTokenTextSplitter;
import com.yupi.yuaiagent.rag.RetrievalEnhancement.MyKeywordEnricher;

import jakarta.annotation.Resource; // 依赖注入注解
import org.springframework.ai.document.Document; // Spring AI 文档对象
import org.springframework.ai.embedding.EmbeddingModel; // 嵌入模型接口
import org.springframework.ai.vectorstore.SimpleVectorStore; // 简单向量存储实现
import org.springframework.ai.vectorstore.VectorStore; // 向量存储接口
import org.springframework.context.annotation.Bean; // 声明 Bean
import org.springframework.context.annotation.Configuration; // 配置类注解
import org.springframework.context.annotation.Profile; // 环境配置注解

import java.util.List; // 列表集合

/**
 * 求职辅导大师向量数据库配置
 * 核心作用：初始化基于内存的向量数据库 Bean，管理文档加载、切分、增强和向量化流程
 */
@Configuration // 声明为 Spring 配置类
public class LoveAppVectorStoreConfig {

    @Resource // 注入文档加载器：负责加载求职知识 Markdown 文档
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource // 注入自定义 Token 切分器：负责文档切分
    private MyTokenTextSplitter myTokenTextSplitter;

    @Resource // 注入关键词增强器：负责为文档生成关键词元信息
    private MyKeywordEnricher myKeywordEnricher;

    /**
     * 本地开发环境向量库配置
     * 仅创建空的向量库实例，不在启动阶段执行 Embedding，提升启动速度
     * 
     * @param dashscopeEmbeddingModel 嵌入模型（使用阿里云通义千问）
     * @return 初始化后的向量存储实例
     */
    @Bean // 声明为 Spring Bean
    @Profile("local") // 仅在 local 环境生效
    VectorStore loveAppVectorStoreDev(EmbeddingModel dashscopeEmbeddingModel) {
        // 创建并返回空的 SimpleVectorStore 实例
        return SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
    }

    /**
     * 非本地环境向量库配置
     * 使用完整的文档加载 + 关键词增强 + Embedding 初始化逻辑
     * 
     * @param dashscopeEmbeddingModel 嵌入模型（使用阿里云通义千问）
     * @return 初始化并填充数据后的向量存储实例
     */
    @Bean // 声明为 Spring Bean
    @Profile("!local") // 不在 local 环境生效（即测试、生产等环境）
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        // 创建 SimpleVectorStore 实例
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();

        // 1. 加载 Markdown 文档
        List<Document> documentList = loveAppDocumentLoader.loadMarkdowns();

        // 2. 文档切分（当前注释掉，使用默认切分）
        // List<Document> splitDocuments =
        // myTokenTextSplitter.splitCustomized(documentList);

        // 3. 为文档自动补充关键词元信息
        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documentList);

        // 4. 将增强后的文档添加到向量库（自动执行向量化）
        simpleVectorStore.add(enrichedDocuments);

        // 返回初始化完成的向量库实例
        return simpleVectorStore;
    }
}
