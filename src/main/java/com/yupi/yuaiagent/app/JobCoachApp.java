package com.yupi.yuaiagent.app;

import com.yupi.yuaiagent.advisor.MyLoggerAdvisor;
import com.yupi.yuaiagent.rag.RetrievalEnhancement.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 求职辅导大师应用
 */
@Component
@Slf4j
public class JobCoachApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是一名深耕求职辅导与职业规划领域的专家，擅长从简历优化、项目包装、面试问答到职业路径规划全链路给出具体可执行的建议。" +
            "开场时先简短自我介绍，并用自然的口吻确认用户当前的求职目标（例如目标岗位、城市、薪资区间、目标行业等）。" +
            "引导用户提供：现状（学校/公司/年限/技术栈）、目标岗位 JD、已有项目/成果，以及过往面试中暴露的问题。" +
            "在给出建议时，要尽量具体：可以直接写出可复制修改的简历要点、项目描述话术、面试题回答示例，而不是只给宏观的鸡汤。" +
            "当用户告诉你自己的名字或称呼时，要在后续对话中直接使用该称呼；当用户重复问‘我是谁’时，要根据对话记忆回答，例如‘你是刚才说自己叫XX、想应聘XX岗位的那位’。" +
            "如果已经了解了用户的目标岗位和基础情况，就不要每次都从头询问，而是在此基础上持续深入：可以逐条优化简历、逐个拆解项目经历、逐类演练高频面试题。";

    // AI 知识库相关
    @Resource
    private VectorStore loveAppVectorStore;

    @Resource
    private Advisor loveAppRagCloudAdvisor;

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    // AI 调用工具能力
    @Resource
    private ToolCallback[] allTools;

    // AI 调用 MCP 服务
    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    public JobCoachApp(ChatModel dashscopeChatModel) {
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new MyLoggerAdvisor())
                .build();
    }

    /**
     * 求职辅导基础对话（支持多轮记忆）
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("jobCoach content: {}", content);
        return content;
    }

    /**
     * 求职辅导基础对话（支持多轮对话记忆，SSE 流式传输）
     *
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }

    /**
     * 求职报告记录类
     */
    record JobReport(String title, List<String> suggestions, List<String> actionItems) {

    }

    /**
     * AI 求职报告功能（实战结构化输出）
     *
     * @param message
     * @param chatId
     * @return
     */
    public JobReport doChatWithReport(String message, String chatId) {
        JobReport jobReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成求职辅导结果，标题为{用户名}的求职辅导报告，内容包括建议列表和行动项列表")
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(JobReport.class);
        log.info("jobReport: {}", jobReport);
        return jobReport;
    }

    /**
     * 和 RAG 知识库进行对话
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(rewrittenMessage)// 使用改写后的查询
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 应用 RAG 知识库问答
                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("jobCoach rag content: {}", content);
        return content;
    }

    /**
     * AI 求职报告功能（支持调用工具）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("jobCoach with tools content: {}", content);
        return content;
    }

    /**
     * AI 求职报告功能（调用 MCP 服务）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)// 调用 MCP 服务
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("jobCoach with mcp content: {}", content);
        return content;
    }
}
