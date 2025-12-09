# AI 超级智能体项目学习指南（Yu AI Agent）

本指南面向 **想通过本项目系统学习 AI 应用与智能体开发** 的同学，帮助你在有限时间内，高效吃透项目涉及的核心技术栈：Spring Boot、Spring AI、LangChain4j、RAG、工具调用、MCP、前端联调等。

---

## 1. 你能从这个项目学到什么？

- **AI 应用开发全流程**：从需求分析、接口设计、Prompt 设计，到部署调试。
- **多种大模型接入方式**：阿里云百炼 / 本地 Ollama / Spring AI 统一抽象。
- **AI 框架实战**：Spring AI、LangChain4j 的核心能力和最佳实践。
- **RAG 知识库**：向量数据库、文档切分、召回与重排序、调优方法。
- **Tool Calling 工具调用**：文件操作、网络搜索、网页抓取、终端、PDF 生成等。
- **MCP 服务开发**：基于 Spring Boot + Spring AI 的 MCP Image Search 服务。
- **AI 智能体设计**：ReAct Agent、自主规划智能体 YuManus 的整体架构思路。
- **前后端联调**：前端调用 AI 服务、SSE 流式返回、接口文档（Knife4j）。

建议你把本仓库作为一个 **长期复用的 AI 模板项目**，以后做别的 AI 项目时可以直接 Copy 思路和代码结构。

---

## 2. 学习前的基础准备

### 2.1 必备技术基础

如果你满足以下条件，会学得更顺畅：

- **Java & Spring Boot 基础**
  - 熟悉 `Controller / Service / Configuration` 等常见分层。
  - 会基本的 REST 接口编写与调试。
- **Maven 基本使用**
  - 能看懂 `pom.xml`，知道如何导入依赖、运行 Spring Boot 项目。
- **前端基础（可选，但推荐）**
  - 理解 HTTP 请求、JSON、简单的前端构建流程即可。

如果你对上述内容还不太熟，建议先花 **1~2 天** 补一下 Spring Boot 入门，然后再开始本项目。

### 2.2 环境准备（简要）

具体请以 `README.md` 为准，这里列出你需要重点关注的：

- **JDK 21**（与 `pom.xml` 中的 `java.version` 保持一致）。
- **Maven 环境**，可使用项目自带的 `mvnw / mvnw.cmd`。
- 一个常用 IDE：IntelliJ IDEA / VS Code + Java 插件。
- 如需完整体验：大模型平台账号（如阿里云百炼）、Search API Key、Pexels API Key（图片搜索 MCP）。

---

## 3. 仓库结构与模块概览

仓库主要包含三个部分：

- **后端主项目**：`yu-ai-agent`
  - 核心 AI 恋爱大师应用 + 超级智能体 YuManus + 工具调用 + RAG 等能力。
- **前端项目**：`yu-ai-agent-frontend`
  - 与后端交互的 Web 前端，体验 AI 恋爱大师和智能体功能。
- **MCP 图片搜索子项目**：`yu-image-search-mcp-server`
  - 基于 Spring Boot 实现的 MCP Server，为大模型提供图片搜索工具。

关键文件与包（只列对学习最重要的）：

- `src/main/java/com/yupi/yuaiagent/YuAiAgentApplication.java`
  - Spring Boot 启动类，了解项目整体启动流程。
- `src/main/resources/application.yml`
  - 大模型、向量数据库、MCP、Search API 等配置入口。
- `src/main/java/com/yupi/yuaiagent/app/LoveApp.java`
  - **恋爱大师应用核心入口**，展示如何封装 `ChatClient`、对话记忆和 Advisor。
- `src/main/java/com/yupi/yuaiagent/tools/ToolRegistration.java`
  - 集中注册项目中的所有 Tool Calling 工具，是理解工具体系的关键入口。
- `yu-image-search-mcp-server/src/main/java/.../ImageSearchTool.java`
  - MCP 图片搜索工具的实现，演示如何集成第三方接口（如 Pexels）。

在学习过程中，建议你一边看代码，一边在 API 文档和前端界面上实际体验功能，形成“**需求 → 接口 → 代码实现**”的完整链路。

---

## 4. 推荐学习路线总览

可以按以下 5 个阶段逐步推进：

1. **第 1 阶段：跑通项目 & 熟悉整体架构**
2. **第 2 阶段：掌握基础 AI 对话能力（恋爱大师应用）**
3. **第 3 阶段：RAG 知识库与工具调用实战**
4. **第 4 阶段：MCP 图片搜索服务与智能体 YuManus**
5. **第 5 阶段：前端联调、性能优化与部署思路**

下面详细展开每个阶段该看什么、做什么练习。

---

## 5. 第 1 阶段：跑通项目 & 熟悉整体架构

**目标**：能在本地成功启动后端、前端（可按需），理解项目的整体模块划分和主干流程。

### 5.1 建议步骤

- **阅读 `README.md` 的项目介绍与功能梳理**
  - 搞清楚：项目要解决什么问题？有哪些核心功能？涉及哪些技术点？
- **阅读 `pom.xml` 与 `application.yml`**
  - 了解项目依赖了哪些 AI 相关库（Spring AI、LangChain4j、PgVector、Knife4j 等）。
  - 找到：大模型配置（DashScope / Ollama）、向量数据库配置、MCP 配置等。
- **启动后端项目**
  - 使用 IDE 运行 `YuAiAgentApplication`。
  - 访问 `http://localhost:8123/api/swagger-ui.html` 或 Knife4j 页面，查看接口列表。
- **（可选）启动前端项目**
  - 进入 `yu-ai-agent-frontend`，根据子项目 `README.md` 执行 `npm install && npm run dev` 或对应命令。

### 5.2 本阶段练习建议

- **练习 1：画出自己的项目架构图**
  - 参考根目录 `README.md` 中的架构图，自己简化画一版（后端 / 前端 / MCP / 向量库 / 大模型等）。
- **练习 2：用一句话概括每个模块职责**
  - 比如：`yu-image-search-mcp-server` —— 为大模型提供联网图片搜索能力的 MCP Server。

---

### 5.3 主要模块职责一览表

| 模块 / 目录                                                                        | 一句话职责说明                                                        |
| ---------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| `yu-ai-agent-frontend`                                                             | 提供聊天与操作界面，通过 HTTP 调用后端 AI 能力。                      |
| `YuAiAgentApplication`                                                             | 后端 Spring Boot 启动入口，加载所有配置和 Bean。                      |
| `AiController`                                                                     | 对外暴露恋爱大师和 Manus 智能体相关的 HTTP 接口。                     |
| `HealthController`                                                                 | 提供简单的健康检查接口，用于探活与监控。                              |
| `LoveApp`                                                                          | 封装“AI 恋爱大师”应用逻辑，处理对话、记忆、RAG、工具调用和 MCP 调用。 |
| `YuManus`                                                                          | 实现 ReAct 风格的自主规划智能体，能组合多种工具完成复杂任务。         |
| `LoveAppVectorStoreConfig`                                                         | 配置恋爱知识库的向量存储，负责加载文档、增强元信息并写入向量库。      |
| `LoveAppDocumentLoader`                                                            | 从 Markdown 等文件中加载原始恋爱知识文档。                            |
| `MyTokenTextSplitter`                                                              | 将长文档按规则切分成适合向量化的小段文本。                            |
| `MyKeywordEnricher`                                                                | 使用大模型为文档补充关键词等元信提升检息，索准确度。                  |
| `ToolRegistration`                                                                 | 集中注册所有可供大模型调用的工具（文件、网络、终端、PDF 等）。        |
| `FileOperationTool` / `WebSearchTool` / `WebScrapingTool` / `PDFGenerationTool` 等 | 各自封装一类具体的工具能力，供智能体和恋爱大师调用。                  |
| `yu-image-search-mcp-server`                                                       | 独立的 MCP 图片搜索服务，为大模型提供联网图片检索能力。               |
| `ImageSearchTool`                                                                  | 调用 Pexels API 按关键字搜索图片，返回图片 URL 列表。                 |

> 建议：先按表格自己在纸上/白板画出一张模块关系图，再对照项目代码与 README 中的架构图，检查是否有理解不一致的地方。

---

## 6. 第 2 阶段：基础 AI 对话能力（恋爱大师应用）

**目标**：理解并能改造 `LoveApp` 等核心类，实现自定义的 AI 对话逻辑和对话记忆。

### 6.1 推荐阅读代码

重点关注：

- `com.yupi.yuaiagent.app.LoveApp`
  - 如何构建 `ChatClient`。
  - 如何设置 `SYSTEM_PROMPT`（系统提示词），控制 AI 人设和对话风格。
  - `MessageWindowChatMemory` 和 `InMemoryChatMemoryRepository` 如何实现多轮对话记忆。
  - `doChat` / `doChatByStream`：同步返回与 SSE 流式返回的差异。
- `application.yml` 中与 `spring.ai` 相关的配置：
  - DashScope 接口 key、默认模型名称。
  - Ollama 本地模型配置（如 `gemma3:1b`）。

### 6.2 实战操作

- 在 API 文档或前端中找到对应的 **恋爱大师对话接口**，尝试：
  - 多轮对话，观察对话记忆是否生效。
  - 修改 Prompt，让 AI 的语气、风格发生明显变化。

### 6.3 本阶段练习建议

- **练习 1：写一个“求职辅导大师”版本**
  - 复制 `LoveApp` 的思路，新建类似的类（名称自定）。
  - 改写 `SYSTEM_PROMPT`，让其变成“简历优化 + 面试辅导专家”。
- **练习 2：控制对话记忆长度**
  - 修改 `MessageWindowChatMemory` 中的 `maxMessages`，对比 3 条 / 20 条对话记忆时的效果差异。

---

## 7. 第 3 阶段：RAG 知识库与工具调用

**目标**：理解 RAG 的基本实现思路和项目中 Tool Calling 的整体设计，并能新增 / 修改一个工具。

### 7.1 RAG 相关

结合 `README.md` 中的 RAG 结构图，关注：

- `spring-ai-pgvector-store` 相关依赖和配置。
- `application.yml` 中 `vectorstore.pgvector` 相关配置（可能默认注释，理解其用途）。
- 了解 RAG 典型流程：文档加载 → 切分 → 向量化 → 存储 → 基于相似度检索 → 重写提示词 → 回答生成。

这一部分的详细实现可以结合课程资料或代码中与 RAG 相关的 `service` / `advisor` 类来学习。

可以结合 `com.yupi.yuaiagent.rag` 包下的几个核心类来理解整体流程：

| 类名                                     | 职责说明                                                                                              |
| ---------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| `LoveAppDocumentLoader`                  | 从 Markdown 等文件中加载“恋爱知识”文档，是 RAG 流程的数据源入口。                                     |
| `MyTokenTextSplitter`                    | 将长文档按规则切分为较短片段，方便向量化与检索。                                                      |
| `MyKeywordEnricher`                      | 使用大模型为文档片段补充关键词等元信息，帮助提高检索准确度。                                          |
| `LoveAppVectorStoreConfig`               | 配置恋爱知识库的 `VectorStore`，负责：构建向量库 → 加载文档 →（可选）切分 → 关键词增强 → 写入向量库。 |
| `PgVectorVectorStoreConfig`              | 针对 PgVector + PostgreSQL 的向量库配置，适合生产级 RAG 部署。                                        |
| `QueryRewriter`                          | 对用户问题进行“查询改写”，使其更适合检索底层文档，从而提升召回质量。                                  |
| `LoveAppRagCloudAdvisorConfig`           | 配置基于云端 RAG 服务的 Advisor，让应用可以使用“云知识库”做检索增强。                                 |
| `LoveAppRagCustomAdvisorFactory`         | 构建自定义 RAG Advisor，灵活组合向量库、文档查询与上下文增强策略。                                    |
| `LoveAppContextualQueryAugmenterFactory` | 构建上下文增强器，在检索前后补充额外上下文信息（如用户状态），让检索结果更贴合场景。                  |

### 7.2 Tool Calling 工具调用

重点文件：

- `com.yupi.yuaiagent.tools.ToolRegistration`
  - 如何通过 `ToolCallback[] allTools()` 集中注册工具。
  - 理解 `FileOperationTool`、`WebSearchTool`、`WebScrapingTool`、`ResourceDownloadTool`、`TerminalOperationTool`、`PDFGenerationTool`、`TerminateTool` 的用途。

结合 Spring AI 文档理解：

- ChatClient 是如何在对话中触发工具调用的。
- 工具方法上如何添加注解（如 `@Tool`、`@ToolParam` 等）。

### 7.3 本阶段练习建议

- **练习 1：新增一个简单工具**
  - 示例：`WeatherQueryTool`，输入城市名，返回 Mock 的天气信息（不必真的调第三方接口）。
  - 把它注册到 `ToolRegistration` 中，并在对话中通过 Prompt 引导模型使用。
- **练习 2：改造 `WebSearchTool` 的结果输出**
  - 比如，对搜索结果做简单格式化，只保留标题和链接，并限制条数。

---

## 8. 第 4 阶段：MCP 图片搜索服务与智能体 YuManus

**目标**：理解 MCP 的基本概念与项目中的落地方式，掌握如何开发一个可被模型调用的独立 MCP 服务；同时理解自主规划智能体的大致设计思路。

### 8.1 MCP 图片搜索服务

子项目：`yu-image-search-mcp-server`

重点文件：

- `YuImageSearchMcpServerApplication`
  - 一个独立的 Spring Boot 应用，提供 MCP Server。
  - 使用 `ToolCallbackProvider` + `MethodToolCallbackProvider` 暴露工具。
- `tools/ImageSearchTool`
  - 使用 `@Service` + `@Tool` 暴露 `searchImage` 工具。
  - 内部通过 `Pexels API` 进行图片搜索，演示如何：
    - 组装请求头和参数。
    - 调用第三方 HTTP API。
    - 解析 JSON 并提取 `medium` 尺寸图片链接列表。

建议结合 `application.yml` 中与 MCP Client 相关的注释配置，理解：

- 主项目如何通过 `spring.ai.mcp.client` 与 MCP Server 建立 SSE / stdio 连接。
- 智能体在需要图片时，如何“远程调用” MCP 提供的 `searchImage` 工具。

### 8.2 自主规划智能体 YuManus（理解思路）

- 在 `README.md` 中阅读关于 **ReAct Agent / YuManus** 的说明与架构图。
- 理解 ReAct 模式中的核心要素：
  - `Thought`（思考）
  - `Action`（调用工具）
  - `Observation`（工具结果）
  - 循环迭代直到完成任务。
- 结合项目中的工具体系（Web 搜索、下载、PDF 生成等），思考 YuManus 如何将“制定约会计划 & 生成 PDF 文档”拆分为多个小步骤。

### 8.3 本阶段练习建议

- **练习 1：修改 `ImageSearchTool` 的结果格式**
  - 例如，把逗号分隔字符串改造成 JSON 数组返回。
- **练习 2：设计一个新 MCP 服务**（不一定要写完）
  - 例如：`yu-note-mcp-server`，为模型提供一个“云笔记”工具（创建笔记、追加内容、列出笔记）。
  - 先写出大致的接口设计和 `Tool` 方法签名。

---

## 9. 第 5 阶段：前端联调、性能优化与部署思路

**目标**：能独立完成一个从前端到后端的完整功能；理解项目部署、配置和简单的性能优化手段。

### 9.1 前端联调

子目录：`yu-ai-agent-frontend`

- 阅读前端 `README.md` 和主要页面源码，理解：
  - 前端如何调用后端的 AI 接口。
  - SSE 流式返回在前端是如何处理和渲染的。
- 自己新增一个简单的前端入口：
  - 例如，增加一个“工具调用 Demo”页面，调用你在第 3 阶段新增的工具。

### 9.2 部署与配置思路

- 学会区分本地开发配置和生产配置（如 `application-local.yml`、`application-prod.yml` 等）。
- 理解 Dockerfile（后端、前端）的基本含义。
- 思考：
  - 如何在云服务器上部署本项目。
  - 如何把大模型 Key、向量库连接信息放到环境变量或配置中心。

### 9.3 本阶段练习建议

- **练习 1：为某个接口增加简单的限流或日志增强**
  - 例如，使用 Spring 拦截器或 AOP 对 AI 调用做统一日志记录。
- **练习 2：整理一份自己的部署笔记**
  - 包括打包命令、环境变量配置、启动脚本等。

---

## 10. 如何复盘与扩展

完成以上 5 个阶段后，你已经具备：

- 独立设计与实现 AI 应用的能力。
- 把大模型接入、RAG、工具调用、MCP、前端联调串起来的实战经验。

接下来可以尝试：

- **做一个完全不同主题的 AI 应用**：
  - 如 AI 学习助手、AI 代码审查助手、AI 知识库 FAQ 等。
  - 保留项目的技术栈和架构，只替换业务逻辑和 Prompt。
- **进一步深入源码与官方文档**：
  - 深挖 Spring AI 官方示例和 OpenManus 等开源项目。
- **为本项目贡献代码 / 二次封装**：
  - 封装一套你自己的工具库、标准 Prompt 模板、通用 RAG 组件。

---

## 11. 建议的学习节奏

如果你是 **在职 / 在校**，每天能投入 2~3 小时，可以参考：

- 第 1 周：完成阶段 1 + 阶段 2（跑通项目 + 恋爱大师应用）。
- 第 2 周：完成阶段 3（RAG + 工具调用），至少新增一个自己的工具。
- 第 3 周：完成阶段 4（MCP + 智能体思路），并动手改造 MCP 工具或设计新服务。
- 第 4 周：完成阶段 5（前端联调 + 部署思路），并实现一个从前端到后端自定义功能。

坚持按这个节奏走完，你不仅能把本项目玩透，还能把它写进简历，作为自己在 AI 方向的核心项目经历来讲。

> 建议：在学习过程中，随时把你踩过的坑、遇到的问题和解决方案记录下来，最终形成一份 **个人学习笔记 / FAQ**，这会在面试和日后复用时帮到你很多。
