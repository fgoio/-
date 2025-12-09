package com.yupi.yuaiagent.rag.RetrievalEnhancement;

import org.springframework.ai.chat.prompt.PromptTemplate; // 提示模板类
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter; // 上下文查询增强器

/**
 * 恋爱大师上下文查询增强器工厂
 * 核心作用：创建用于 RAG 生成阶段的上下文查询增强器，控制空上下文处理逻辑
 * 在 RAG 流程中，若用户查询与知识库无关（如询问天气、编程问题等），检索环节可能返回空结果。
 * 该工厂通过统一的空上下文处理逻辑，确保模型不会脱离 “恋爱大师” 的角色，同时引导用户咨询相关问题或联系客服，提升用户体验。
 */
public class LoveAppContextualQueryAugmenterFactory {

    /**
     * 创建上下文查询增强器实例
     * 
     * @return 配置好的上下文查询增强器实例
     */
    public static ContextualQueryAugmenter createInstance() {
        // 创建空上下文提示模板：当 RAG 检索不到相关内容时返回的提示
        PromptTemplate emptyContextPromptTemplate = new PromptTemplate("""
                你应该输出下面的内容：
                抱歉，我只能回答恋爱相关的问题，别的没办法帮到您哦，
                有问题可以联系编程导航客服 https://codefather.cn
                """);

        // 使用构建器模式创建上下文查询增强器
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false) // 不允许空上下文
                .emptyContextPromptTemplate(emptyContextPromptTemplate) // 设置空上下文时的提示模板
                .build();
    }
}
