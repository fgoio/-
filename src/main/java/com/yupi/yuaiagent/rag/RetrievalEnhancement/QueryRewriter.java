package com.yupi.yuaiagent.rag.RetrievalEnhancement;

import org.springframework.ai.chat.client.ChatClient; // Spring AI 聊天客户端构建器
import org.springframework.ai.chat.model.ChatModel; // Spring AI 聊天模型
import org.springframework.ai.rag.Query; // RAG 查询对象
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer; // 查询转换器接口
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer; // 查询重写转换器
import org.springframework.stereotype.Component; // 注册为 Spring Bean

/**
 * 查询重写器
 * 核心作用：优化用户查询，生成更适合向量检索的查询语句，提升检索效果
 * 优化用户查询语句。
 * 作用：通过大模型将原始查询（如 “怎么让对方更爱我”）重写为更适合向量检索的表述（如 “恋爱中增进感情的方法”），提升检索匹配度。
 * 必要性：用户的自然语言查询可能模糊或口语化，重写可让查询更贴合知识库中的文档表述。
 */
@Component // 注入 Spring 容器，可被其他组件注入使用
public class QueryRewriter {

    // 查询转换器实例，用于执行查询重写
    private final QueryTransformer queryTransformer;

    /**
     * 构造函数，初始化查询重写转换器
     * 
     * @param dashscopeChatModel 大模型实例（使用阿里云通义千问）
     */
    public QueryRewriter(ChatModel dashscopeChatModel) {
        // 创建聊天客户端构建器
        ChatClient.Builder builder = ChatClient.builder(dashscopeChatModel);

        // 初始化查询重写转换器
        queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(builder) // 设置聊天客户端构建器
                .build();
    }

    /**
     * 执行查询重写
     * 将用户原始查询转换为更适合向量检索的查询语句
     *
     * @param prompt 用户原始查询语句
     * @return 重写后的查询语句
     */
    public String doQueryRewrite(String prompt) {
        // 将原始查询转换为 RAG Query 对象
        Query query = new Query(prompt);

        // 执行查询重写，获取优化后的查询
        Query transformedQuery = queryTransformer.transform(query);

        // 返回重写后的查询文本
        return transformedQuery.text();
    }
}
