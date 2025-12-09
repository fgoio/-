package com.yupi.yuaiagent.rag.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi; // 阿里云通义千问 API 客户端
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever; // 阿里云文档检索器
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions; // 阿里云文档检索器选项
import lombok.extern.slf4j.Slf4j; // 日志注解（Lombok）
import org.springframework.ai.chat.client.advisor.api.Advisor; // 聊天客户端增强顾问接口
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor; // 检索增强顾问
import org.springframework.ai.rag.retrieval.search.DocumentRetriever; // 文档检索器接口
import org.springframework.beans.factory.annotation.Value; // 读取配置值
import org.springframework.context.annotation.Bean; // 声明 Bean
import org.springframework.context.annotation.Configuration; // 配置类注解

/**
 * 初始化 RAG 核心组件
 * 恋爱大师云端 RAG 增强顾问配置
 * 核心作用：配置基于阿里云知识库服务的 RAG 增强顾问，实现云端知识库检索
 */
@Configuration // 声明为 Spring 配置类
@Slf4j // 启用日志记录
public class LoveAppRagCloudAdvisorConfig {

        @Value("${spring.ai.dashscope.api-key}") // 从配置文件读取阿里云通义千问 API 密钥
        private String dashScopeApiKey;

        /**
         * 创建基于阿里云知识库的 RAG 增强顾问
         * 
         * @return 配置好的云端 RAG 增强顾问实例
         */
        @Bean // 声明为 Spring Bean
        public Advisor loveAppRagCloudAdvisor() {
                // 1. 构建阿里云通义千问 API 客户端
                DashScopeApi dashScopeApi = DashScopeApi.builder()
                                .apiKey(dashScopeApiKey) // 设置 API 密钥
                                .build();

                // 2. 定义知识库索引名称
                final String KNOWLEDGE_INDEX = "恋爱大师";

                // 3. 创建阿里云文档检索器
                DocumentRetriever dashScopeDocumentRetriever = new DashScopeDocumentRetriever(dashScopeApi,
                                DashScopeDocumentRetrieverOptions.builder()
                                                .withIndexName(KNOWLEDGE_INDEX) // 设置知识库索引名称
                                                .build());

                // 4. 构建并返回检索增强顾问
                return RetrievalAugmentationAdvisor.builder()
                                .documentRetriever(dashScopeDocumentRetriever) // 设置文档检索器
                                .build();
        }
}
