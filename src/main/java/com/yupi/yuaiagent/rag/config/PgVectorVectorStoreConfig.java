package com.yupi.yuaiagent.rag.config;

import com.yupi.yuaiagent.rag.DocumentLoadingandProcessing.LoveAppDocumentLoader;
import jakarta.annotation.Resource; // 依赖注入注解
import org.springframework.ai.document.Document; // Spring AI 文档对象
import org.springframework.ai.embedding.EmbeddingModel; // 嵌入模型接口
import org.springframework.ai.vectorstore.VectorStore; // 向量存储接口
import org.springframework.ai.vectorstore.pgvector.PgVectorStore; // PostgreSQL 向量存储实现
import org.springframework.context.annotation.Bean; // 声明 Bean
import org.springframework.jdbc.core.JdbcTemplate; // JDBC 模板

import java.util.List; // 列表集合

// 导入距离类型常量：余弦距离
import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;
// 导入索引类型常量：HNSW 索引（分层导航小世界）
import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType.HNSW;

/**
 * PostgreSQL 向量库配置类
 * 核心作用：配置基于 PostgreSQL + PgVector 扩展的向量存储，适合生产环境使用
 * 注：当前为方便开发调试和部署，已临时注释 @Configuration 注解
 * 如果需要使用 PgVector 存储知识库，取消注释即可启用
 */
// @Configuration // 声明为 Spring 配置类（当前注释）
public class PgVectorVectorStoreConfig {

    @Resource // 注入文档加载器：负责加载恋爱知识 Markdown 文档
    private LoveAppDocumentLoader loveAppDocumentLoader;

    /**
     * 创建并初始化 PgVector 向量存储实例
     * 
     * @param jdbcTemplate            JDBC 模板，用于数据库操作
     * @param dashscopeEmbeddingModel 嵌入模型（使用阿里云通义千问）
     * @return 初始化并填充数据后的 PgVector 向量存储实例
     */
    @Bean // 声明为 Spring Bean
    public VectorStore pgVectorVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel dashscopeEmbeddingModel) {
        // 构建 PgVectorStore 实例
        VectorStore vectorStore = PgVectorStore.builder(jdbcTemplate, dashscopeEmbeddingModel)
                .dimensions(1536) // 向量维度：默认使用模型维度或 1536
                .distanceType(COSINE_DISTANCE) // 距离计算方式：余弦距离（默认）
                .indexType(HNSW) // 索引类型：HNSW 索引（默认）
                .initializeSchema(true) // 是否初始化表结构：是（默认 false）
                .schemaName("public") // 数据库 schema：public（默认）
                .vectorTableName("vector_store") // 向量表名：vector_store（默认）
                .maxDocumentBatchSize(10000) // 最大文档批量大小：10000（默认）
                .build();

        // 1. 加载 Markdown 文档
        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();

        // 2. 将文档添加到向量库（自动执行向量化）
        vectorStore.add(documents);

        // 返回初始化完成的向量库实例
        return vectorStore;
    }
}
