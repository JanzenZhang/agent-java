package com.agent.core;

import com.agent.llm.LLMClient;
import com.agent.llm.LLMClient.Response;
import com.agent.tool.ToolDef;
import com.agent.tool.ToolResult;

import java.util.ArrayList;
import java.util.List;

public class Agent {
    private final LLMClient llm;
    private final ToolRegistry registry;
    private final Memory memory;
    private final AgentConfig config;

    private static final String SYSTEM_PROMPT = """
            You are an intelligent AI Agent. Follow the ReAct paradigm:
            - THOUGHT: analyze what needs to be done
            - ACTION: tool_name(args) — call a tool if needed
            - After receiving OBSERVATION, provide FINAL answer if you have enough information
            - FINAL: provide the final answer to the user
            """;

    public Agent(LLMClient llm, ToolRegistry registry, AgentConfig config) {
        this.llm = llm;
        this.registry = registry;
        this.config = config;
        this.memory = new Memory(config.getMemorySize());
    }

    public String run(String userInput) {
        memory.add("User", userInput);
        List<ToolDef> tools = new ArrayList<>(registry.listAll());

        if (config.isVerbose()) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("[USER] " + userInput);
            System.out.println("=".repeat(60));
        }

        String currentContext = userInput;

        for (int iter = 1; iter <= config.getMaxIterations(); iter++) {
            if (config.isVerbose()) {
                System.out.println("\n--- Iteration " + iter + " ---");
            }

            Response response = llm.chat(SYSTEM_PROMPT, currentContext, tools);

            if (response.getType() == Response.Type.TEXT) {
                String text = response.getContent();
                System.out.println("\n[FINAL ANSWER] " + text);
                memory.add("Assistant", text);
                return text;
            }

            // Execute tool call
            String toolName = response.getToolName();
            String toolArgs = response.getToolArgs();

            if (config.isVerbose()) {
                System.out.println("[THINK] 调用工具: " + toolName);
                System.out.println("[ACTION] " + toolName + "(" + toolArgs + ")");
            }

            ToolDef tool = registry.get(toolName);
            if (tool == null) {
                String err = "未知工具: " + toolName;
                if (config.isVerbose()) System.out.println("[ERROR] " + err);
                currentContext = "Error: " + err;
                continue;
            }

            ToolResult result = executeTool(tool, toolArgs);

            if (config.isVerbose()) {
                System.out.println("[OBSERVATION] " + result);
            }

            memory.add("System", "Tool " + toolName + ": " + result);

            // Follow-up: ask LLM to process the observation
            String followUpContext = "User request: " + userInput
                    + "\nTool called: " + toolName + "(" + toolArgs + ")"
                    + "\nObservation: " + result
                    + "\n\nBased on the observation above, provide your FINAL answer or call another tool if needed.";

            Response followUp = llm.chat(SYSTEM_PROMPT, followUpContext, tools);

            if (followUp.getType() == Response.Type.TEXT) {
                String finalText = followUp.getContent();
                int finalIdx = finalText.indexOf("FINAL:");
                if (finalIdx >= 0) {
                    finalText = finalText.substring(finalIdx + 6).trim();
                }
                System.out.println("\n[FINAL ANSWER] " + finalText);
                memory.add("Assistant", finalText);
                return finalText;
            }

            // Another tool call needed — update context and continue
            currentContext = followUpContext;
            if (config.isVerbose()) {
                System.out.println("[THINK] 继续调用: " + followUp.getToolName());
            }
        }

        String fallback = "达到最大迭代次数，任务未完成。";
        System.out.println("\n[FINAL ANSWER] " + fallback);
        return fallback;
    }

    private ToolResult executeTool(ToolDef tool, String args) {
        if (args.isEmpty()) {
            return tool.invoke();
        }
        String[] parsed = parseArgs(args);
        Object[] invokeArgs = new Object[tool.paramCount()];
        for (int i = 0; i < tool.paramCount() && i < parsed.length; i++) {
            invokeArgs[i] = parsed[i].trim();
        }
        return tool.invoke(invokeArgs);
    }

    private String[] parseArgs(String args) {
        if (args == null || args.isEmpty()) return new String[0];
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        for (char c : args.toCharArray()) {
            if (c == '"' || c == '«' || c == '»') {
                inQuote = !inQuote;
            } else if (c == ',' && !inQuote) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts.toArray(new String[0]);
    }
}
