package com.agent.tool.impl;

import com.agent.tool.Tool;
import com.agent.tool.ToolResult;

public class WebSearchTool {

    @Tool(name = "web_search", description = "执行网络搜索，参数: query(搜索关键词)")
    public ToolResult webSearch(String query) {
        // Simulated search results
        String results = "=== 搜索结果: \"" + query + "\" ===\n"
                + "1. Java Agent 技术概述 - AI Agent 是一种能够自主感知环境、做出决策并执行动作的智能实体。\n"
                + "   在 Java 生态中，可以通过 Spring AI、LangChain4j 等框架构建 Agent 应用。\n"
                + "2. ReAct 模式 - Reasoning + Acting 是当前主流的 Agent 设计范式：思考→行动→观察→循环。\n"
                + "3. Tool Calling - Agent 通过 Function Calling 机制调用外部工具，扩展自身能力边界。\n"
                + "4. 多 Agent 协作 - 多个 Agent 可通过消息传递协作完成复杂任务，类似微服务架构。\n"
                + "================================\n";
        return ToolResult.success(results);
    }
}
