package com.yupi.yuaiagent.controller;

import com.yupi.yuaiagent.agent.YuManus;
import com.yupi.yuaiagent.app.LoveApp;
import com.yupi.yuaiagent.app.JobCoachApp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RestController
@RequestMapping("/ai")
@Tag(name = "AI 能力接口", description = "AI 恋爱大师应用与 Manus 超级智能体相关接口")
public class AiController {

    @Resource
    private LoveApp loveApp;

    @Resource
    private JobCoachApp jobCoachApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;

    /**
     * 同步调用 AI 恋爱大师应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @Operation(summary = "同步调用 AI 恋爱大师应用")
    @GetMapping("/love_app/chat/sync")
    public String doChatWithLoveAppSync(String message, String chatId) {
        return loveApp.doChat(message, chatId);
    }

    /**
     * 同步调用 AI 求职辅导大师应用
     */
    @Operation(summary = "同步调用 AI 求职辅导大师应用")
    @GetMapping("/job_coach/chat/sync")
    public String doChatWithJobCoachSync(String message, String chatId) {
        return jobCoachApp.doChat(message, chatId);
    }

    /**
     * SSE 流式调用 AI 求职辅导大师应用（返回字符串流）
     */
    @Operation(summary = "SSE 流式调用 AI 求职辅导大师应用（返回字符串流）")
    @GetMapping(value = "/job_coach/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithJobCoachSSE(String message, String chatId) {
        return jobCoachApp.doChatByStream(message, chatId);
    }

    /**
     * SSE 流式调用 AI 求职辅导大师应用（ServerSentEvent）
     */
    @Operation(summary = "SSE 流式调用 AI 求职辅导大师应用（ServerSentEvent）")
    @GetMapping(value = "/job_coach/chat/server_sent_event")
    public Flux<ServerSentEvent<String>> doChatWithJobCoachServerSentEvent(String message, String chatId) {
        return jobCoachApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 求职辅导大师应用（SseEmitter）
     */
    @Operation(summary = "SSE 流式调用 AI 求职辅导大师应用（SseEmitter）")
    @GetMapping(value = "/job_coach/chat/sse_emitter")
    public SseEmitter doChatWithJobCoachServerSseEmitter(String message, String chatId) {
        // 创建一个超时时间较长的 SseEmitter
        SseEmitter sseEmitter = new SseEmitter(180000L); // 3 分钟超时
        // 获取 Flux 响应式数据流并且直接通过订阅推送给 SseEmitter
        jobCoachApp.doChatByStream(message, chatId)
                .subscribe(chunk -> {
                    try {
                        sseEmitter.send(chunk);
                    } catch (IOException e) {
                        sseEmitter.completeWithError(e);
                    }
                }, sseEmitter::completeWithError, sseEmitter::complete);
        // 返回
        return sseEmitter;
    }

    /**
     * 调用 AI 求职辅导大师应用（使用 RAG 知识库）
     */
    @Operation(summary = "调用 AI 求职辅导大师应用（使用 RAG 知识库）")
    @GetMapping("/job_coach/chat/rag")
    public String doChatWithJobCoachRag(String message, String chatId) {
        return jobCoachApp.doChatWithRag(message, chatId);
    }

    /**
     * 调用 AI 求职辅导大师应用（支持调用工具）
     */
    @Operation(summary = "调用 AI 求职辅导大师应用（支持调用工具）")
    @GetMapping("/job_coach/chat/tools")
    public String doChatWithJobCoachTools(String message, String chatId) {
        return jobCoachApp.doChatWithTools(message, chatId);
    }

    /**
     * 调用 AI 求职辅导大师应用（支持调用 MCP 服务）
     */
    @Operation(summary = "调用 AI 求职辅导大师应用（支持调用 MCP 服务）")
    @GetMapping("/job_coach/chat/mcp")
    public String doChatWithJobCoachMcp(String message, String chatId) {
        return jobCoachApp.doChatWithMcp(message, chatId);
    }

    /**
     * SSE 流式调用 AI 恋爱大师应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @Operation(summary = "SSE 流式调用 AI 恋爱大师应用（返回字符串流）")
    @GetMapping(value = "/love_app/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppSSE(String message, String chatId) {
        return loveApp.doChatByStream(message, chatId);
    }

    /**
     * SSE 流式调用 AI 恋爱大师应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @Operation(summary = "SSE 流式调用 AI 恋爱大师应用（ServerSentEvent）")
    @GetMapping(value = "/love_app/chat/server_sent_event")
    public Flux<ServerSentEvent<String>> doChatWithLoveAppServerSentEvent(String message, String chatId) {
        return loveApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 恋爱大师应用
     *
     * @param message
     * @param chatId
     * @return
     */
    @Operation(summary = "SSE 流式调用 AI 恋爱大师应用（SseEmitter）")
    @GetMapping(value = "/love_app/chat/sse_emitter")
    public SseEmitter doChatWithLoveAppServerSseEmitter(String message, String chatId) {
        // 创建一个超时时间较长的 SseEmitter
        SseEmitter sseEmitter = new SseEmitter(180000L); // 3 分钟超时
        // 获取 Flux 响应式数据流并且直接通过订阅推送给 SseEmitter
        loveApp.doChatByStream(message, chatId)
                .subscribe(chunk -> {
                    try {
                        sseEmitter.send(chunk);
                    } catch (IOException e) {
                        sseEmitter.completeWithError(e);
                    }
                }, sseEmitter::completeWithError, sseEmitter::complete);
        // 返回
        return sseEmitter;
    }

    /**
     * 流式调用 Manus 超级智能体
     *
     * @param message
     * @return
     */
    @Operation(summary = "流式调用 Manus 超级智能体")
    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String message) {
        YuManus yuManus = new YuManus(allTools, dashscopeChatModel);
        return yuManus.runStream(message);
    }
}
