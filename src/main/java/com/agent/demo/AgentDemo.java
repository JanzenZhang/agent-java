package com.agent.demo;

import com.agent.core.Agent;
import com.agent.core.AgentConfig;
import com.agent.core.ToolRegistry;
import com.agent.llm.MockLLMClient;
import com.agent.tool.impl.*;

import java.util.List;

public class AgentDemo {

    private final Agent agent;

    public AgentDemo() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(new CalculatorTool());
        registry.register(new FileOpsTool());
        registry.register(new WebSearchTool());
        registry.register(new DateTimeTool());
        registry.register(new WeatherTool());

        AgentConfig config = AgentConfig.defaultConfig();
        agent = new Agent(new MockLLMClient(), registry, config);
    }

    public void runAllDemos() {
        List<Runnable> demos = List.of(
                this::demo1MathCalculation,
                this::demo2DateTimeQuery,
                this::demo3WebSearch,
                this::demo4FileOperations,
                this::demo5WeatherCheck,
                this::demo6MultiStepTask
        );

        for (int i = 0; i < demos.size(); i++) {
            System.out.println("\n\n" + "*".repeat(60));
            System.out.println("*** DEMO " + (i + 1) + " ***");
            System.out.println("*".repeat(60));
            demos.get(i).run();

            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
            }
        }

        System.out.println("\n\n" + "#".repeat(60));
        System.out.println("所有演示完成！Agent 展示了以下能力：");
        System.out.println("  1. 工具调用 (Tool Calling)");
        System.out.println("  2. 多步推理 (Multi-step Reasoning)");
        System.out.println("  3. 记忆管理 (Memory Management)");
        System.out.println("  4. ReAct 循环 (Reasoning + Acting)");
        System.out.println("  5. 条件判断与决策 (Conditional Logic)");
        System.out.println("#".repeat(60));
    }

    // Demo 1: 数学计算
    private void demo1MathCalculation() {
        agent.run("帮我计算 (123 + 456) * 7 / 3 的结果");
    }

    // Demo 2: 日期时间查询
    private void demo2DateTimeQuery() {
        agent.run("今天是几号？现在几点了？");
    }

    // Demo 3: 网络搜索
    private void demo3WebSearch() {
        agent.run("请搜索一下关于 Java Agent 技术的最新信息");
    }

    // Demo 4: 文件操作
    private void demo4FileOperations() {
        agent.run("帮我创建一个名为 agent_demo.txt 的文件，写入内容「Hello from Java Agent! 这是自动生成的文件。」，创建完后读取这个文件确认内容");
    }

    // Demo 5: 天气查询
    private void demo5WeatherCheck() {
        agent.run("查询一下深圳今天的天气怎么样？");
    }

    // Demo 6: 多步任务 - 查询天气并按条件创建文件
    private void demo6MultiStepTask() {
        agent.run("查询北京天气，如果温度超过30度就创建一个高温提醒文件 high_temp_alert.txt");
    }
}
