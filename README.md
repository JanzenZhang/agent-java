# Java AI Agent

基于纯 Java 实现的 AI Agent 项目，展示现代 AI Agent 的核心能力：工具调用（Tool Calling）、多步推理（Multi-step Reasoning）、记忆管理（Memory Management）和 ReAct 循环。

## 项目结构

```
agent-java/
├── pom.xml
└── src/main/java/com/agent/
    ├── AgentApplication.java          # 入口
    ├── core/
    │   ├── Agent.java                 # ReAct 主循环
    │   ├── AgentConfig.java           # 配置（最大迭代数、记忆容量、verbose）
    │   ├── Memory.java                # 对话记忆（滑动窗口）
    │   └── ToolRegistry.java          # 工具注册中心
    ├── llm/
    │   ├── LLMClient.java             # LLM 客户端接口
    │   └── MockLLMClient.java         # 模拟 LLM，展示完整推理链路
    ├── tool/
    │   ├── Tool.java                  # @Tool 注解
    │   ├── ToolDef.java               # 工具元数据
    │   ├── ToolResult.java            # 工具执行结果
    │   └── impl/
    │       ├── CalculatorTool.java    # 数学计算（递归下降解析器）
    │       ├── FileOpsTool.java       # 文件读写
    │       ├── WebSearchTool.java     # 模拟网络搜索
    │       ├── DateTimeTool.java      # 日期时间查询
    │       └── WeatherTool.java       # 模拟天气查询
    └── demo/
        └── AgentDemo.java             # 6 个演示场景
```

## 核心设计

### ReAct 循环

Agent 采用 Reasoning + Acting 范式，每轮迭代经历四个阶段：

```
[USER] → [THINK] → [ACTION] → [OBSERVATION] → [FINAL ANSWER]
                        ↑                          │
                        └────── 继续调用工具 ────────┘
```

### 工具系统

通过 `@Tool` 注解声明工具，`ToolRegistry` 在启动时自动扫描并注册：

```java
public class CalculatorTool {
    @Tool(name = "calculate", description = "执行数学计算，支持加减乘除和括号")
    public ToolResult calculate(String expression) {
        // ...
    }
}
```

新增工具只需添加注解并注册即可。

### 模拟 LLM

`MockLLMClient` 通过规则匹配模拟 LLM 推理过程，无需外部 API Key。完整展示：

- **初始请求分析**：根据用户意图选择合适工具
- **观察结果处理**：解析工具返回，决定下一步行动或给出最终答案
- **多步任务编排**：条件判断（如"温度超过30度则创建提醒文件"）

## 运行

```bash
# 编译
javac -d target/classes $(find src -name "*.java")

# 运行
java -cp target/classes com.agent.AgentApplication
```

或使用 Maven：

```bash
mvn compile exec:java -Dexec.mainClass="com.agent.AgentApplication"
```

## 演示场景

| # | 场景 | 说明 |
|---|------|------|
| 1 | 数学计算 | `(123 + 456) * 7 / 3` |
| 2 | 日期时间 | 查询当前日期和时间 |
| 3 | 网络搜索 | 搜索 Java Agent 技术信息 |
| 4 | 文件操作 | 创建文件并写入内容，然后读取确认 |
| 5 | 天气查询 | 查询指定城市天气 |
| 6 | 条件判断 | 查询北京天气，超过30°C则创建高温提醒文件 |
