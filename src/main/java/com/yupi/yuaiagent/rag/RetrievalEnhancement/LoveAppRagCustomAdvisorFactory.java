package com.yupi.yuaiagent.rag.RetrievalEnhancement;

import org.springframework.ai.chat.client.advisor.api.Advisor; // 聊天客户端增强顾问接口
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor; // 检索增强顾问
import org.springframework.ai.rag.retrieval.search.DocumentRetriever; // 文档检索器接口
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever; // 向量存储文档检索器
import org.springframework.ai.vectorstore.VectorStore; // 向量存储接口
import org.springframework.ai.vectorstore.filter.Filter; // 向量存储过滤条件
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder; // 过滤条件构建器

/**
 * 恋爱大师自定义 RAG 检索增强顾问工厂
 *  创建带状态过滤的自定义 RAG 顾问。
 * 作用：根据用户情感状态（如 “已婚”）过滤文档，只检索匹配状态的内容，提升回答的针对性。
 * 必要性：不同情感状态的用户需求差异大（如单身用户关注追求技巧，已婚用户关注家庭关系），过滤可减少无关信息干扰。
 */
public class LoveAppRagCustomAdvisorFactory {

        /**
         * 创建自定义的 RAG 检索增强顾问
         * 为不同情感状态的用户提供针对性的文档检索
         *
         * @param vectorStore 向量存储实例，用于文档检索
         * @param status      用户情感状态（如：单身、恋爱、已婚）
         * @return 配置好的自定义 RAG 检索增强顾问
         */
        public static Advisor createLoveAppRagCustomAdvisor(VectorStore vectorStore, String status) {
                // 1. 构建文档过滤条件：只检索与用户当前情感状态匹配的文档
                Filter.Expression expression = new FilterExpressionBuilder()
                                .eq("status", status) // 相等过滤：匹配 status 字段等于指定值的文档
                                .build();

                // 2. 创建向量存储文档检索器
                DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                                .vectorStore(vectorStore) // 设置向量存储实例
                                .filterExpression(expression) // 设置过滤条件
                                .similarityThreshold(0.5) // 相似度阈值：只返回相似度大于等于 0.5 的文档
                                .topK(3) // 返回最相关的 3 个文档
                                .build();

                // 3. 构建并返回检索增强顾问
                return RetrievalAugmentationAdvisor.builder()
                                .documentRetriever(documentRetriever) // 设置文档检索器
                                .queryAugmenter(LoveAppContextualQueryAugmenterFactory.createInstance()) // 设置查询增强器
                                .build();
        }
}
