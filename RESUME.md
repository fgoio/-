# AI 超级智能体项目 (yu-ai-agent)

## 项目概述

`yu-ai-agent` 是一个基于 Spring AI 和 LangChain4j 开发的 AI 智能体项目，旨在提供完整的 AI 应用开发实战教程，帮助开发者掌握新时代 AI 核心技术。项目包含 AI 恋爱大师应用和自主规划智能体两大核心功能，支持多轮对话、RAG 知识库、工具调用、MCP 服务等高级特性。

## 核心功能

### 1. AI 恋爱大师应用
- **多轮对话支持**：基于 Spring AI ChatMemory 实现对话记忆持久化
- **RAG 知识库问答**：整合自定义恋爱知识库，提供精准情感指导
- **工具调用能力**：自主调用多种工具完成任务，如网页搜索、文件操作等
- **MCP 服务集成**：支持调用外部 MCP 服务，如图片搜索服务
- **结构化输出**：通过 Spring AI 实现恋爱报告等结构化内容生成

### 2. 自主规划智能体 (YuManus)
- **ReAct 模式实现**：基于 ReAct 框架构建，具备推理和行动能力
- **多工具协同**：整合网页搜索、资源下载、PDF 生成等工具
- **任务自主规划**：能根据用户需求制定完整执行计划
- **文档生成能力**：自动生成结构化文档，如约会计划 PDF

### 3. 工具生态
- **WebSearchTool**：联网搜索功能
- **FileOperationTool**：文件操作工具
- **PDFGenerationTool**：PDF 文档生成
- **ResourceDownloadTool**：资源下载工具
- **TerminalOperationTool**：终端命令执行
- **WebScrapingTool**：网页内容抓取
- **WeatherQueryTool**：天气查询功能

### 4. MCP 服务框架
- **MCP 客户端/服务端**：完整的 MCP 协议实现
- **多通信策略**：支持 STDIO 等多种通信方式
- **动态工具注册**：支持运行时注册和管理 MCP 工具
- **配置化管理**：灵活的 MCP 服务配置体系

## 技术栈

| 类别 | 技术 | 版本 | 用途 |
|------|------|------|------|
| **核心框架** | Spring Boot | 3.x | 后端应用框架 |
| **AI 框架** | Spring AI | - | AI 应用开发核心框架 |
| | LangChain4j | - | AI 智能体开发 |
| **向量数据库** | PgVector | - | 向量存储和检索 |
| **AI 协议** | MCP | - | 模型上下文协议 |
| **开发语言** | Java | 21 | 后端开发 |
| **前端技术** | Vue 3 | - | 前端应用开发 |
| **构建工具** | Maven | - | 项目构建和依赖管理 |
| **部署方式** | Serverless | - | 云原生部署 |

## 项目架构

### 整体架构
```
┌───────────────────────────────────────────────────────────────────┐
│                     AI 超级智能体系统                              │
├─────────────────┬───────────────────────┬─────────────────────────┤
│  AI 恋爱大师应用 │ 自主规划智能体 YuManus  │       MCP 服务框架      │
├─────────────────┼───────────────────────┼─────────────────────────┤
│  Spring AI      │  ReAct 模式           │  MCP 客户端/服务端      │
│  LangChain4j    │  工具调用链           │  多通信策略             │
│  RAG 知识库     │  任务规划引擎         │  动态工具注册           │
├─────────────────┼───────────────────────┼─────────────────────────┤
│  对话记忆       │  自主推理机制         │  配置化管理             │
│  结构化输出     │  多工具协同           │  服务发现与注册         │
└─────────────────┴───────────────────────┴─────────────────────────┘
```

### 核心模块

1. **Agent 模块**
   - `BaseAgent`：智能体基类，定义核心接口
   - `ReActAgent`：基于 ReAct 模式的智能体实现
   - `ToolCallAgent`：工具调用智能体
   - `YuManus`：自主规划智能体实现

2. **RAG 模块**
   - 文档加载与处理：`LoveAppDocumentLoader`、`MyTokenTextSplitter`
   - 检索增强：`MyKeywordEnricher`、`QueryRewriter`
   - 向量存储配置：`LoveAppVectorStoreConfig`、`PgVectorVectorStoreConfig`

3. **MCP 模块**
   - 配置管理：`MCPConfig`、`MCPConfigLoader`
   - 通信策略：`MCPCommunicationStrategy`、`STDIOCommunicationStrategy`
   - 工具适配：`MCPToolAdapter`、`MCPToolRegistration`

4. **工具模块**
   - 工具定义：`AITool` 接口及多种实现
   - 工具包装：`ToolWrapper`
   - 工具注册：`ToolRegistration`

## 技术亮点

1. **全栈 AI 开发实战**
   - 覆盖 AI 应用开发全流程
   - 从基础接入到高级智能体构建

2. **主流 AI 技术整合**
   - Spring AI 核心特性深度实战
   - LangChain4j 智能体开发
   - MCP 协议完整实现

3. **RAG 全链路优化**
   - 文档 ETL 流程
   - 向量数据库应用
   - 查询增强技术
   - 检索策略调优

4. **工具生态完善**
   - 多种实用工具实现
   - 灵活的工具调用机制
   - 可扩展的工具注册体系

5. **云原生部署支持**
   - Serverless 计算服务适配
   - 容器化部署支持
   - 云数据库集成

## 应用场景

- **情感咨询服务**：AI 恋爱大师提供专业情感指导
- **智能助手**：自主规划智能体完成各种任务
- **知识库问答**：基于自定义知识库的精准问答
- **自动化工作流**：多工具协同完成复杂任务
- **AI 应用开发学习**：完整的 AI 开发实战教程

## 学习价值

通过学习本项目，开发者可以掌握：

- AI 大模型的 4 种接入方式
- Spring AI 核心特性（Advisor、ChatMemory、结构化输出等）
- RAG 知识库实战、原理和调优技巧
- PgVector 向量数据库应用
- Tool Calling 工具调用实战及原理
- MCP 模型上下文协议和服务开发
- AI 智能体原理和自主开发
- AI 服务化和 Serverless 部署上线

## 项目结构

```
yu-ai-agent/
├── src/
│   ├── main/
│   │   ├── java/com/yupi/yuaiagent/
│   │   │   ├── agent/          # 智能体核心实现
│   │   │   ├── app/            # 应用实现（恋爱大师、智能体）
│   │   │   ├── chatmemory/     # 对话记忆实现
│   │   │   ├── controller/     # API 控制器
│   │   │   ├── mcp/            # MCP 协议实现
│   │   │   ├── rag/            # RAG 知识库相关
│   │   │   └── tools/          # 工具实现
│   │   └── resources/          # 配置文件和资源
│   └── test/                   # 测试代码
├── yu-ai-agent-frontend/       # 前端应用
├── yu-image-search-mcp-server/ # MCP 服务示例
└── pom.xml                     # Maven 配置
```

## 快速开始

### 环境要求
- Java 21+
- Maven 3.6+
- Spring Boot 3.x

### 启动方式

1. **克隆项目**
   ```bash
   git clone https://github.com/liyupi/yu-ai-agent.git
   cd yu-ai-agent
   ```

2. **构建项目**
   ```bash
   mvn clean package
   ```

3. **启动应用**
   ```bash
   mvn spring-boot:run
   ```

4. **访问应用**
   - API 文档：http://localhost:8080/doc.html
   - 健康检查：http://localhost:8080/health

## 核心 API

### AI 控制器
- `POST /api/ai/chat` - AI 对话接口
- `POST /api/ai/rag` - RAG 知识库问答
- `POST /api/ai/agent` - 智能体调用接口

### MCP 控制器
- `POST /api/mcp/register` - MCP 工具注册
- `POST /api/mcp/call` - MCP 工具调用

### 健康检查
- `GET /health` - 服务健康状态

## 技术文档

- [项目学习指南](LEARNING_GUIDE.md)
- [MCP 文件文档](MCP_FILES_DOC.md)
- [AI 大模型接入示例](src/main/java/com/yupi/yuaiagent/demo/invoke/)
- [RAG 实战示例](src/main/java/com/yupi/yuaiagent/demo/rag/)

## 作者与贡献

- **作者**：[程序员鱼皮](https://yuyuanweb.feishu.cn/wiki/Abldw5WkjidySxkKxU2cQdAtnah)
- **项目地址**：https://github.com/liyupi/yu-ai-agent
- **视频教程**：https://www.bilibili.com/video/BV1UoLezKEbm

## 许可证

MIT License

## 后续规划

- 支持更多 AI 大模型
- 扩展工具生态
- 智能体工作流可视化
- 多智能体协作
- 更完善的监控和日志系统

---

**yu-ai-agent** - 让 AI 开发更简单，让智能体更强大！