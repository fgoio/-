# MCP (Model Context Protocol) 文件详细介绍

## 1. 概述

本文档详细介绍 yu-ai-agent 项目中 MCP (Model Context Protocol) 相关文件的用途、功能、实现细节以及文件缺失的影响。
每个文件的核心作用、依赖关系和缺失后果都将详细说明，帮助开发者理解 MCP 系统的整体架构和关键组件。

## 2. 核心 MCP 组件

### 2.1 MCPService.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/MCPService.java`

**核心作用**：MCP 服务的中央管理器，负责管理与多个 MCP 服务器的连接和工具调用，是 MCP 系统的核心调度器。

**主要功能**：

- 管理多个 MCP 客户端连接
- 转换 MCP 工具为系统可用的 AITool 格式
- 处理工具调用请求
- 管理 MCP 工具的生命周期

**依赖关系**：

- 依赖 `MCPClient` 进行服务器连接和通信
- 依赖 `MCPToolAdapter` 进行工具适配
- 被 `MCPManager` 和 `MCPController` 调用

**缺失影响**：

- MCP 系统将完全无法工作，无法连接和管理任何 MCP 服务器
- AI 代理无法调用任何外部 MCP 工具
- 所有 MCP 相关 API 将返回 500 错误

**存在价值**：

- 实现了 MCP 服务器的集中管理
- 提供了 MCP 工具与 AI 系统的桥梁
- 支持多服务器并行连接和调用

**主要方法**：

- `connectToServer()`：连接到指定的 MCP 服务器，返回连接成功的工具列表
- `convertToAITools()`：将 MCP 工具转换为 yu-ai-agent 可用的 AITool 格式
- `callTool()`：调用指定服务器上的 MCP 工具
- `disconnectServer()`：断开与指定 MCP 服务器的连接
- `getConnectedServers()`：获取已连接的 MCP 服务器列表
- `getServerTools()`：获取指定服务器上的所有工具
- `shutdown()`：关闭所有 MCP 连接

### 2.2 MCPClient.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/MCPClient.java`

**核心作用**：与单个 MCP 服务器通信的客户端实现，负责建立连接、发送请求和接收响应。

**主要功能**：

- 启动和管理 MCP 服务器进程
- 建立与 MCP 服务器的通信通道
- 发送 MCP 请求并接收响应
- 处理 MCP 协议初始化

**依赖关系**：

- 依赖 `MCPCommunicationStrategy` 实现不同通信方式
- 依赖 MCP 模型类 (`MCPRequest`, `MCPResponse`, `MCPTool`)
- 被 `MCPService` 调用管理

**缺失影响**：

- 无法与任何 MCP 服务器建立通信
- `MCPService` 将无法连接任何 MCP 服务器
- 所有 MCP 工具调用将失败

**存在价值**：

- 实现了 MCP 协议的客户端通信逻辑
- 支持不同通信策略（如 STDIO）
- 提供了可靠的 MCP 服务器连接管理

**主要方法**：

- `connect()`：启动 MCP 服务器进程并建立连接
- `callTool()`：调用 MCP 服务器上的工具
- `disconnect()`：断开与 MCP 服务器的连接
- `isConnected()`：检查与 MCP 服务器的连接状态

### 2.3 MCPManager.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/MCPManager.java`

**核心作用**：MCP 工具的配置管理器，负责从配置文件加载 MCP 服务器配置，管理预定义和自定义 MCP 工具连接。

**主要功能**：

- 从配置文件加载 MCP 服务器配置
- 管理预定义工具和自定义工具连接
- 提供 MCP 工具的集中访问点
- 支持本地和远程 MCP 服务器

**依赖关系**：

- 依赖 `MCPConfigLoader` 加载配置
- 依赖 `MCPService` 进行实际的服务器连接
- 被 `MCPToolRegistration` 和 `MCPController` 调用

**缺失影响**：

- 无法加载和管理 MCP 服务器配置
- 无法连接预定义的 MCP 工具
- 自定义 MCP 工具连接功能失效

**存在价值**：

- 实现了配置驱动的 MCP 工具管理
- 支持预定义工具和自定义工具的灵活配置
- 提供了 MCP 工具的统一访问接口
- 支持本地和远程 MCP 服务器

**主要方法**：

- `loadConfig()`：使用 MCPConfigLoader 加载配置
- `getPredefinedToolConfig()`：获取预定义工具的配置
- `connectPredefinedTools()`：连接预定义的 MCP 工具
- `connectCustomServer()`：连接自定义 MCP 服务器
- `disconnectServer()`：断开指定服务器的连接
- `getAllConnectedTools()`：获取所有已连接的 MCP 工具

### 2.4 MCPToolAdapter.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/MCPToolAdapter.java`

**核心作用**：MCP 工具与系统 AITool 接口的适配器，负责将 MCPTool 封装为 AITool 以便系统调用。

**主要功能**：

- 实现 `AITool` 接口，使 MCP 工具可被系统识别
- 处理 MCP 工具的执行逻辑
- 解析输入参数并转换工具结果

**依赖关系**：

- 依赖 `MCPTool` 模型类
- 依赖 `MCPClient` 进行工具调用
- 被 `MCPService` 用于工具转换

**缺失影响**：

- MCP 工具无法适配到系统的 AITool 接口
- AI 代理无法识别和调用任何 MCP 工具
- MCP 工具无法集成到 Spring AI 框架

**存在价值**：

- 实现了 MCP 工具与系统工具接口的无缝对接
- 支持动态工具名称和描述获取
- 处理了工具调用的参数解析和结果转换

**主要方法**：

- `execute()`：执行 MCP 工具调用，返回执行结果
- `parseInputToArguments()`：解析输入字符串为参数 Map

### 2.5 MCPToolRegistration.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/MCPToolRegistration.java`

**核心作用**：MCP 工具的注册管理器，负责将 MCP 工具注册到 AI 框架，是 MCP 工具与 Spring AI 框架的集成点。

**主要功能**：

- 管理 MCP 工具的注册流程
- 生成 MCP 工具的包装列表
- 提供已连接 MCP 工具的访问接口

**依赖关系**：

- 依赖 `MCPManager` 获取已连接的 MCP 工具
- 被 `ToolRegistration` 调用，集成到 Spring AI 框架

**缺失影响**：

- MCP 工具无法注册到 Spring AI 框架
- AI 代理无法发现和调用 MCP 工具
- `ToolRegistration` 将无法获取 MCP 工具列表

**存在价值**：

- 实现了 MCP 工具与 Spring AI 框架的集成
- 提供了 MCP 工具的统一注册入口
- 支持动态获取已连接的 MCP 工具

**主要方法**：

- `registerMCPTools()`：注册 MCP 工具，返回可用的 MCP 工具列表
- `getMCPToolWrappers()`：将 MCP 工具转换为 ToolWrapper 列表
- `getAllConnectedMCPTools()`：获取所有已连接的 MCP 工具

### 2.6 MCPCommunicationStrategy.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/strategy/MCPCommunicationStrategy.java`

**核心作用**：MCP 通信策略的抽象接口，定义了与 MCP 服务器通信的标准方法，支持不同通信方式的扩展。

**主要功能**：

- 定义 MCP 通信的标准接口
- 支持不同通信方式的实现（如 STDIO、SSE）
- 提供通信策略的切换能力

**依赖关系**：

- 被 `MCPClient` 用于实现不同通信方式
- 被 `MCPStrategyFactory` 用于创建策略实例

**缺失影响**：

- MCP 系统将无法支持不同的通信方式
- 无法扩展新的通信协议
- `MCPClient` 将无法实现通信功能

**存在价值**：

- 实现了通信方式的解耦和扩展
- 支持策略模式，便于切换通信方式
- 为未来添加 SSE、WebSocket 等通信方式提供了基础

**主要方法**：

- `connect()`：连接到 MCP 服务器
- `disconnect()`：断开与 MCP 服务器的连接
- `sendRequest()`：发送 MCP 请求
- `readResponse()`：读取 MCP 响应
- `initializeProtocol()`：初始化 MCP 协议

### 2.7 STDIOCommunicationStrategy.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/strategy/STDIOCommunicationStrategy.java`

**核心作用**：基于标准输入输出的 MCP 通信策略实现，是当前 MCP 系统的主要通信方式。

**主要功能**：

- 通过标准输入输出与 MCP 服务器通信
- 管理 MCP 服务器进程
- 处理 STDIO 通信的错误监控

**依赖关系**：

- 实现 `MCPCommunicationStrategy` 接口
- 被 `MCPStrategyFactory` 用于创建 STDIO 通信实例

**缺失影响**：

- MCP 系统将无法使用 STDIO 通信方式
- 无法连接基于进程的 MCP 服务器
- 大部分 MCP 工具将无法使用

**存在价值**：

- 实现了可靠的 STDIO 通信方式
- 支持基于进程的 MCP 服务器
- 提供了错误流监控和处理

### 2.8 MCPStrategyFactory.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/strategy/MCPStrategyFactory.java`

**核心作用**：MCP 通信策略的工厂类，负责创建不同类型的通信策略实例，是策略模式的核心工厂。

**主要功能**：

- 根据策略类型创建通信策略实例
- 根据命令类型自动推断通信策略
- 提供默认策略支持

**依赖关系**：

- 依赖 `MCPCommunicationStrategy` 接口
- 依赖具体的策略实现类（如 `STDIOCommunicationStrategy`）
- 被 `MCPClient` 用于创建通信策略实例

**缺失影响**：

- 无法创建和管理不同类型的通信策略
- MCP 通信方式将无法扩展
- `MCPClient` 将无法获取通信策略实例

**存在价值**：

- 实现了通信策略的集中创建和管理
- 支持策略类型的动态选择
- 为未来添加新的通信策略提供了便利

## 3. MCP 配置管理

### 3.1 MCPConfig.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/config/MCPConfig.java`

**核心作用**：MCP 配置管理类，提供类型安全的 MCP 配置访问，管理所有 MCP 服务器配置。

**主要功能**：

- 管理多个 MCP 服务器配置
- 提供类型安全的配置访问方法
- 支持启用/禁用 MCP 服务
- 支持全局默认策略配置

**依赖关系**：

- 依赖 `MCPServerConfig` 类
- 被 `MCPConfigLoader` 用于加载配置
- 被 `MCPManager` 用于访问配置

**缺失影响**：

- MCP 配置将失去类型安全保障
- 配置管理将变得复杂和不安全
- 无法统一管理 MCP 配置

**存在价值**：

- 提供了类型安全的配置管理
- 简化了配置访问和管理
- 支持灵活的配置扩展

**主要方法**：

- `getServerConfig()`：获取指定服务器的配置
- `addServerConfig()`：添加或更新服务器配置
- `removeServerConfig()`：移除服务器配置
- `hasServerConfig()`：检查服务器配置是否存在

### 3.2 MCPServerConfig.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/config/MCPServerConfig.java`

**核心作用**：MCP 服务器配置类，提供类型安全的 MCP 服务器配置，支持多种类型的 MCP 服务器。

**主要功能**：

- 支持本地 STDIO 类型 MCP 服务器配置
- 支持远程 HTTP 类型 MCP 服务器配置
- 提供通信策略、超时和重试配置

**依赖关系**：

- 被 `MCPConfig` 类引用
- 被 `MCPManager` 用于获取服务器配置

**缺失影响**：

- MCP 服务器配置将失去类型安全保障
- 无法支持远程 HTTP MCP 服务器
- 配置管理将变得复杂

**存在价值**：

- 提供了类型安全的服务器配置
- 支持多种类型的 MCP 服务器
- 支持灵活的配置扩展

**主要字段**：

- `command`：启动命令（用于本地 STDIO 类型）
- `args`：命令参数列表（用于本地 STDIO 类型）
- `env`：环境变量映射（用于本地 STDIO 类型）
- `type`：MCP 服务器类型（stdio 或 http）
- `strategy`：通信策略类型
- `timeout`：连接超时时间（毫秒）
- `retryEnabled`：是否启用重试机制
- `retryCount`：重试次数
- `retryInterval`：重试间隔（毫秒）
- `url`：MCP 服务器 URL（用于 HTTP 类型）
- `headers`：HTTP 请求头（用于 HTTP 类型）
- `inputs`：输入参数配置（用于 HTTP 类型）

### 3.3 MCPConfigLoader.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/config/MCPConfigLoader.java`

**核心作用**：MCP 配置加载器，负责从 JSON 文件加载 MCP 配置，提供类型安全的配置加载机制。

**主要功能**：

- 从类路径加载 mcp-servers.json 配置文件
- 支持指定路径加载配置文件
- 提供配置验证功能
- 处理配置加载错误

**依赖关系**：

- 依赖 `MCPConfig` 和 `MCPServerConfig` 类
- 被 `MCPManager` 用于加载配置

**缺失影响**：

- 无法从 JSON 文件加载配置
- 配置加载将变得复杂和不安全
- 无法验证配置有效性

**存在价值**：

- 提供了简单易用的配置加载机制
- 支持类型安全的配置解析
- 提供配置验证功能
- 完善的错误处理

**主要方法**：

- `loadConfig()`：从默认路径加载配置
- `loadConfig(String configPath)`：从指定路径加载配置
- `validateConfig(MCPConfig config)`：验证配置有效性

## 4. MCP 模型文件

### 4.1 MCPRequest.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/model/MCPRequest.java`

**核心作用**：MCP 协议的请求模型，定义了与 MCP 服务器通信的请求格式，是 MCP 通信的基础数据结构。

**主要功能**：

- 封装 MCP 请求的 ID、方法和参数
- 支持 JSON-RPC 2.0 协议格式
- 提供请求的序列化和反序列化支持

**依赖关系**：

- 被 `MCPClient` 和 `MCPCommunicationStrategy` 用于发送请求
- 依赖 Jackson 库进行 JSON 序列化

**缺失影响**：

- 无法构建和发送 MCP 请求
- MCP 客户端与服务器的通信将完全中断
- 所有 MCP 工具调用将失败

**存在价值**：

- 实现了 MCP 协议的请求格式
- 支持标准的 JSON-RPC 2.0 协议
- 提供了类型安全的请求构建方式

**主要字段**：

- `id`：请求 ID，用于标识请求和响应的对应关系
- `method`：请求方法，如 "initialize"、"tools/list"、"tools/call"
- `params`：请求参数，包含方法的具体参数

### 3.2 MCPResponse.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/model/MCPResponse.java`

**核心作用**：MCP 协议的响应模型，定义了 MCP 服务器返回的响应格式，是 MCP 通信的基础数据结构。

**主要功能**：

- 封装 MCP 响应的 ID、结果和错误信息
- 支持 JSON-RPC 2.0 协议格式
- 提供响应的序列化和反序列化支持

**依赖关系**：

- 被 `MCPClient` 和 `MCPCommunicationStrategy` 用于解析响应
- 依赖 `MCPError` 模型类
- 依赖 Jackson 库进行 JSON 序列化

**缺失影响**：

- 无法解析 MCP 服务器返回的响应
- MCP 客户端无法获取工具调用结果
- 所有 MCP 工具调用将无法得到结果

**存在价值**：

- 实现了 MCP 协议的响应格式
- 支持标准的 JSON-RPC 2.0 协议
- 提供了类型安全的响应解析方式

**主要字段**：

- `id`：响应 ID，与请求 ID 对应
- `result`：请求结果，包含方法的返回数据
- `error`：错误信息，请求失败时包含错误详情

### 3.3 MCPError.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/model/MCPError.java`

**核心作用**：MCP 协议的错误模型，定义了 MCP 服务器返回的错误格式，用于表示 MCP 通信中的错误信息。

**主要功能**：

- 封装 MCP 错误的代码、消息和附加数据
- 支持 JSON-RPC 2.0 协议的错误格式
- 提供错误信息的结构化表示

**依赖关系**：

- 被 `MCPResponse` 用于表示错误响应
- 依赖 Jackson 库进行 JSON 序列化

**缺失影响**：

- 无法表示 MCP 通信中的错误信息
- 错误响应将无法正确解析
- 工具调用失败时无法获取详细错误信息

**存在价值**：

- 实现了 MCP 协议的错误格式
- 支持标准的 JSON-RPC 2.0 错误格式
- 提供了结构化的错误信息表示

**主要字段**：

- `code`：错误代码，用于标识错误类型
- `message`：错误消息，包含错误的详细描述
- `data`：错误数据，包含错误的附加信息

### 3.4 MCPTool.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/model/MCPTool.java`

**核心作用**：MCP 工具的元数据模型，定义了 MCP 服务器提供的工具的基本信息，是 MCP 工具的核心描述。

**主要功能**：

- 封装 MCP 工具的名称、描述和输入模式
- 提供工具的元数据信息
- 支持工具的动态发现和调用

**依赖关系**：

- 依赖 `InputSchema` 模型类定义输入参数
- 被 `MCPToolAdapter` 用于工具适配
- 被 `MCPClient` 和 `MCPCommunicationStrategy` 用于工具发现

**缺失影响**：

- 无法表示和描述 MCP 工具
- 工具适配将无法进行
- AI 代理无法获取工具的元数据信息

**存在价值**：

- 实现了 MCP 工具的元数据描述
- 支持工具的动态发现和调用
- 提供了工具输入参数的结构化定义

**主要字段**：

- `name`：工具名称，唯一标识工具
- `description`：工具描述，说明工具的功能
- `inputSchema`：输入参数模式，定义工具的输入参数格式

### 3.5 InputSchema.java

**路径**：`src/main/java/com/yupi/yuaiagent/mcp/model/InputSchema.java`

**核心作用**：MCP 工具的输入参数模式模型，定义了 MCP 工具的输入参数格式，基于 JSON Schema 标准。

**主要功能**：

- 定义 MCP 工具的输入参数结构
- 支持参数类型、属性和必填项定义
- 符合 JSON Schema 格式规范

**依赖关系**：

- 被 `MCPTool` 用于定义工具的输入参数
- 依赖 Jackson 库进行 JSON 序列化

**缺失影响**：

- 无法定义 MCP 工具的输入参数格式
- AI 代理无法了解工具的参数要求
- 工具调用时无法进行参数验证

**存在价值**：

- 实现了标准的 JSON Schema 输入定义
- 支持复杂的参数结构定义
- 提供了工具参数的结构化描述

**主要字段**：

- `type`：参数类型，如 "object"
- `properties`：参数属性，定义具体的参数名称、类型和描述
- `required`：必填参数列表

## 4. 控制器文件

### 4.1 MCPController.java

**路径**：`src/main/java/com/yupi/yuaiagent/controller/MCPController.java`

**核心作用**：MCP 系统的 REST API 控制器，提供完整的 MCP 工具管理 API，是外部系统与 MCP 系统的交互接口。

**主要功能**：

- 提供 MCP 工具的连接、断开、查询等 API
- 支持预定义工具和自定义工具连接
- 管理 MCP 连接的生命周期

**依赖关系**：

- 依赖 `MCPManager` 进行工具管理
- 依赖 `MCPService` 进行服务器连接
- 被前端或外部系统调用

**缺失影响**：

- 无法通过 API 管理 MCP 工具
- 无法动态连接和断开 MCP 服务器
- 外部系统无法与 MCP 系统交互

**存在价值**：

- 提供了完整的 MCP 工具管理 API
- 支持预定义工具和自定义工具连接
- 实现了 MCP 连接的生命周期管理

**主要接口**：

- `GET /api/mcp/predefined-tools`：获取预定义的 MCP 工具列表
- `POST /api/mcp/connect/predefined`：连接预定义的 MCP 工具
- `POST /api/mcp/connect/custom`：连接自定义 MCP 服务器
- `GET /api/mcp/connected-servers`：获取已连接的 MCP 服务器列表
- `GET /api/mcp/connected-tools`：获取已连接的所有 MCP 工具
- `DELETE /api/mcp/disconnect/{serverName}`：断开与指定 MCP 服务器的连接
- `DELETE /api/mcp/shutdown`：关闭所有 MCP 连接

## 5. 工具系统集成

### 5.1 ToolRegistration.java

**路径**：`src/main/java/com/yupi/yuaiagent/tools/ToolRegistration.java`

**核心作用**：系统工具的注册中心，负责管理所有工具实例，包括本地工具和 MCP 工具，是工具系统的核心注册点。

**MCP 相关功能**：

- 注册 MCP 工具到 yu-ai-agent 系统
- 生成包含 MCP 工具的 ToolWrapper 列表
- 将 MCP 工具集成到 Spring AI 框架

**依赖关系**：

- 依赖 `MCPToolRegistration` 获取 MCP 工具列表
- 被 Spring AI 框架调用，获取所有可用工具

**缺失影响**：

- MCP 工具无法集成到系统工具列表
- Spring AI 框架无法发现和调用 MCP 工具
- 工具系统将无法统一管理本地工具和 MCP 工具

**存在价值**：

- 实现了工具系统的集中注册和管理
- 支持本地工具和 MCP 工具的统一管理
- 实现了与 Spring AI 框架的集成

**实现细节**：

- 注入 `MCPToolRegistration` 实例
- 在 `allTools()` 方法中注册 MCP 工具
- 在 `toolWrappers()` 方法中添加 MCP 工具包装

### 5.2 ToolCategory.java

**路径**：`src/main/java/com/yupi/yuaiagent/tools/model/ToolCategory.java`

**核心作用**：工具分类枚举，定义了系统支持的工具类型，包括 MCP 工具，用于工具的分类和标识。

**MCP 相关功能**：

- 定义了 `MCP` 枚举值，用于标识 MCP 工具
- 为 MCP 工具提供专门的分类标识

**依赖关系**：

- 被 `AITool` 接口用于工具分类
- 被 `MCPToolAdapter` 用于标识 MCP 工具

**缺失影响**：

- MCP 工具无法与其他工具区分
- 工具系统无法对 MCP 工具进行特殊处理
- 工具调用时无法根据分类进行路由

**存在价值**：

- 为 MCP 工具提供了明确的分类标识
- 支持工具的分类管理和路由
- 便于系统对不同类型工具进行特殊处理

**实现细节**：

```java
/**
 * MCP工具
 */
MCP("mcp");
```

## 6. MCP 服务器示例

### 6.1 yu-image-search-mcp-server

**路径**：`yu-image-search-mcp-server/`

**核心作用**：MCP 服务器的示例实现，提供图像搜索功能，展示如何实现一个 MCP 服务器，是开发者学习和扩展 MCP 服务器的参考。

**主要功能**：

- 实现图像搜索功能
- 作为 MCP 服务器示例
- 支持标准输入输出模式

**依赖关系**：

- 依赖 Spring AI MCP 服务器库
- 被主项目通过 MCP 协议调用

**缺失影响**：

- 缺少 MCP 服务器的示例实现
- 开发者无法参考示例实现自定义 MCP 服务器
- 图像搜索功能将无法使用

**存在价值**：

- 提供了完整的 MCP 服务器示例
- 展示了如何实现 MCP 工具
- 支持图像搜索功能

**主要文件**：

- `YuImageSearchMcpServerApplication.java`：Spring Boot 应用主类
- `ImageSearchTool.java`：图像搜索工具实现

## 7. 配置文件

### 7.1 mcp-servers.json

**路径**：`src/main/resources/mcp-servers.json`

**核心作用**：MCP 服务器的配置文件，存储预定义 MCP 服务器的配置信息，是 MCP 系统的重要配置来源。

**主要功能**：

- 定义预定义 MCP 服务器的命令、参数和环境变量
- 支持多种 MCP 服务器配置
- 提供配置驱动的 MCP 服务器管理

**依赖关系**：

- 被 `MCPManager` 加载和解析
- 用于配置 MCP 服务器的启动参数

**缺失影响**：

- 无法加载预定义的 MCP 服务器配置
- `MCPManager` 将无法获取预定义工具配置
- 所有预定义 MCP 工具将无法使用

**存在价值**：

- 提供了集中的 MCP 服务器配置管理
- 支持配置驱动的 MCP 服务器启动
- 便于添加和管理多个 MCP 服务器

**配置格式**：

```json
{
  "mcpServers": {
    "server-name": {
      "command": "启动命令",
      "args": ["参数1", "参数2"],
      "env": {
        "环境变量1": "值1"
      }
    }
  }
}
```

**示例配置**：

```json
{
  "mcpServers": {
    "amap-maps": {
      "command": "npx.cmd",
      "args": ["-y", "@amap/amap-maps-mcp-server"],
      "env": {
        "AMAP_MAPS_API_KEY": "2342f1a9d4e794ad9344644e7096b3e1"
      }
    },
    "yu-image-search-mcp-server": {
      "command": "java",
      "args": [
        "-Dspring.ai.mcp.server.stdio=true",
        "-Dspring.main.web-application-type=none",
        "-Dlogging.pattern.console=",
        "-jar",
        "yu-image-search-mcp-server/target/yu-image-search-mcp-server-0.0.1-SNAPSHOT.jar"
      ],
      "env": {}
    },
    "weather": {
      "command": "npx",
      "args": ["-y", "@h1deya/mcp-server-weather"],
      "env": {}
    }
  }
}
```

## 8. 测试文件

### 8.1 MCPFunctionTest.java

**路径**：`src/test/java/com/yupi/yuaiagent/mcp/MCPFunctionTest.java`

**核心作用**：MCP 功能的测试类，测试 MCP 系统的基本功能，确保 MCP 系统的正确性和可靠性。

**测试内容**：

- MCPManager 初始化
- 预定义工具配置获取
- MCPService 初始化
- ToolCategory.MCP 枚举值

**依赖关系**：

- 依赖所有 MCP 核心组件
- 用于 MCP 系统的功能验证

**缺失影响**：

- 无法验证 MCP 系统的基本功能
- 难以发现 MCP 系统的潜在问题
- 无法确保 MCP 系统的正确性

**存在价值**：

- 验证 MCP 系统的基本功能
- 确保 MCP 组件的正确初始化
- 提供 MCP 系统的测试基准

### 8.2 MCPControllerTest.java

**路径**：`src/test/java/com/yupi/yuaiagent/controller/MCPControllerTest.java`

**核心作用**：MCP REST API 的测试类，测试 MCP 控制器提供的 API 接口，确保 API 的正确性和可靠性。

**测试内容**：

- 获取预定义工具列表
- 获取已连接的服务器列表
- 获取已连接的工具列表

**依赖关系**：

- 依赖 `MCPController` 和相关 MCP 组件
- 用于 API 接口的功能验证

**缺失影响**：

- 无法验证 MCP API 的正确性
- 难以发现 API 接口的潜在问题
- 无法确保 API 接口的可靠性

**存在价值**：

- 验证 MCP API 接口的正确性
- 确保 API 接口的可靠运行
- 提供 API 接口的测试基准

## 9. 调用关系与系统架构

MCP 系统采用分层架构设计，各组件之间通过明确的接口进行通信，形成了完整的调用链。以下是 MCP 系统的核心调用关系：

```
┌─────────────────────────────────────────────────────────────────────┐
│                     AI Agent (YuManus)                            │
└─────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     ToolCallingManager                             │
└─────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     MCPToolAdapter                                │
├─────────────────┬─────────────────┬─────────────────────────┤
│  execute()      │  MCPClient      │  callTool()             │
└─────────────────┴─────────────────┴─────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     MCPService                                    │
├─────────────────┬─────────────────┬─────────────────────────┤
│  connectToServer() │  convertToAITools() │  disconnectServer()    │
└─────────────────┴─────────────────┴─────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     MCPManager                                    │
├─────────────────┬─────────────────┬─────────────────────────┤
│  connectPredefinedTools() │  connectCustomServer()  │  getAllConnectedTools() │
└─────────────────┴─────────────────┴─────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     MCPToolRegistration                           │
├─────────────────┬─────────────────┬─────────────────────────┤
│  registerMCPTools() │  getMCPToolWrappers()  │  getAllConnectedMCPTools() │
└─────────────────┴─────────────────┴─────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     ToolRegistration                              │
├─────────────────┬─────────────────┬─────────────────────────┤
│  allTools()     │  toolWrappers()  │  注册到Spring AI框架      │
└─────────────────┴─────────────────┴─────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     MCPController                                 │
├─────────────────┬─────────────────┬─────────────────────────┤
│  REST API 接口  │  MCP 工具管理   │  连接生命周期管理       │
└─────────────────┴─────────────────┴─────────────────────────┘
```

## 10. 使用流程

1. **配置 MCP 服务器**：在 `mcp-servers.json` 中配置 MCP 服务器的命令、参数和环境变量
2. **系统启动**：系统启动时，`ToolRegistration` 注册 MCP 工具到 Spring AI 框架
3. **连接 MCP 服务器**：通过 REST API 连接预定义工具或自定义服务器，`MCPManager` 加载配置并调用 `MCPService` 建立连接
4. **工具适配**：`MCPService` 调用 `MCPToolAdapter` 将 MCP 工具转换为 AITool 格式
5. **AI 调用 MCP 工具**：AI 代理在思考过程中选择并调用 MCP 工具，通过 `ToolCallingManager` 执行调用
6. **工具执行**：`MCPToolAdapter` 调用 `MCPClient` 发送请求到 MCP 服务器，获取执行结果
7. **结果处理**：工具结果返回给 AI 代理，继续思考或返回最终结果
8. **断开连接**：通过 REST API 断开特定服务器连接或关闭所有连接

## 11. 系统健壮性与容错机制

MCP 系统设计了多种容错机制，确保在文件缺失或组件故障时能够优雅处理：

1. **依赖注入容错**：关键组件采用依赖注入方式，缺失时会导致系统启动失败，但会给出明确的错误信息
2. **配置容错**：`mcp-servers.json` 缺失时，系统会使用默认配置，不影响核心功能
3. **通信容错**：MCP 通信失败时，会返回明确的错误信息，不会导致系统崩溃
4. **工具调用容错**：单个 MCP 工具调用失败时，不会影响其他工具的正常使用
5. **服务器连接容错**：单个 MCP 服务器连接失败时，不会影响其他服务器的正常使用

## 12. 总结

MCP (Model Context Protocol) 是 yu-ai-agent 项目的核心扩展机制，通过完整的文件体系实现了与外部工具的通信和集成。每个文件都扮演着重要角色，缺失任何关键文件都会对系统产生不同程度的影响。

**核心设计原则**：

- 分层架构：清晰的分层设计，各组件职责明确
- 依赖注入：通过依赖注入实现组件解耦
- 策略模式：支持多种通信方式的扩展
- 配置驱动：支持通过配置文件灵活管理 MCP 服务器
- 容错设计：具备良好的容错机制，确保系统可靠运行

**扩展建议**：

- 未来可以添加 SSE 通信策略，支持基于 HTTP 的 MCP 服务器
- 可以添加 WebSocket 通信策略，支持双向实时通信
- 可以添加更多的 MCP 工具示例，扩展系统功能
- 可以增强配置文件的验证和容错能力

通过理解 MCP 系统的文件体系和依赖关系，开发者可以更好地扩展和维护 MCP 系统，为 AI 代理添加更多强大的外部工具能力。
