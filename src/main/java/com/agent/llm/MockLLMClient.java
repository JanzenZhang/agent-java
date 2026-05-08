package com.agent.llm;

import com.agent.tool.ToolDef;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MockLLMClient implements LLMClient {

    private static final Pattern TOOL_PATTERN = Pattern.compile(
            "ACTION:\\s*(\\w+)(?:\\((.*)\\))?"
    );

    @Override
    public Response chat(String systemPrompt, String userMessage, List<ToolDef> tools) {
        String thought = reason(userMessage, tools);
        return parseResponse(thought, tools);
    }

    private String reason(String message, List<ToolDef> tools) {
        // --- Phase: follow-up after tool observation ---
        if (message.contains("Observation:")) {
            return handleObservation(message, tools);
        }

        // --- Phase: initial user request ---
        return handleInitialRequest(message, tools);
    }

    private String handleObservation(String message, List<ToolDef> tools) {
        String lower = message.toLowerCase();
        String obs = extractObservedData(message).replace("SUCCESS: ", "").replace("ERROR: ", "");

        // After weather check, decide on file creation for high temp
        if (lower.contains("get_weather") && lower.contains("35") && lower.contains("高温")) {
            return "THOUGHT: 北京温度35°C超过30度，需要创建高温提醒文件。\n"
                    + "ACTION: write_file(high_temp_alert.txt, 高温提醒：北京当前温度35°C，请注意防暑降温！)";
        }
        if (lower.contains("get_weather")) {
            return "FINAL: 天气查询结果：" + obs;
        }

        // After web search, summarize
        if (lower.contains("web_search")) {
            return "FINAL: 搜索完成，以下是关于 Java Agent 技术的信息：\n" + obs;
        }

        // After date/time query
        if (lower.contains("get_datetime")) {
            return "FINAL: 当前日期时间是：" + obs;
        }

        // After file write, check if we should read
        if (lower.contains("write_file") && (lower.contains("读取") || lower.contains("确认") || lower.contains("read"))) {
            return "THOUGHT: 文件写入完成，现在读取文件确认内容。\n"
                    + "ACTION: read_file(agent_demo.txt)";
        }

        // After file read
        if (lower.contains("read_file")) {
            return "FINAL: 文件操作完成。" + obs;
        }

        // After file write (no read needed)
        if (lower.contains("write_file")) {
            return "FINAL: " + obs;
        }

        // After calculation
        if (lower.contains("calculate")) {
            return "FINAL: 计算结果：" + obs;
        }

        return "FINAL: 任务完成。" + obs;
    }

    private String handleInitialRequest(String message, List<ToolDef> tools) {
        String lower = message.toLowerCase();

        // Multi-step: weather + conditional file creation
        if ((lower.contains("天气") || lower.contains("温度")) && lower.contains("北京")) {
            return "THOUGHT: 查询北京天气信息。\nACTION: get_weather(北京)";
        }
        if (lower.contains("天气")) {
            String city = extractCity(message);
            return "THOUGHT: 查询" + city + "天气。\nACTION: get_weather(" + city + ")";
        }

        // File operations: check for create+write first, then read
        if (lower.contains("创建") && lower.contains("文件")) {
            String filename = extractFilename(message);
            String content = extractContent(message);
            return "THOUGHT: 创建文件并写入内容。\nACTION: write_file(" + filename + ", " + content + ")";
        }
        if (lower.contains("读取") || lower.contains("读")) {
            String filename = extractFilename(message);
            return "THOUGHT: 读取文件内容。\nACTION: read_file(" + filename + ")";
        }

        // Math calculation
        if (containsMath(message)) {
            String expr = extractExpression(message);
            return "THOUGHT: 进行数学计算。\nACTION: calculate(" + expr + ")";
        }

        // Date/time
        if (lower.contains("日期") || lower.contains("时间") || lower.contains("今天") || lower.contains("现在") || lower.contains("几号") || lower.contains("几点")) {
            return "THOUGHT: 查询当前日期时间。\nACTION: get_datetime()";
        }

        // Search
        if (lower.contains("搜索")) {
            String query = extractSearchQuery(message);
            return "THOUGHT: 搜索相关信息。\nACTION: web_search(" + query + ")";
        }

        return "FINAL: 你好！我是 Java Agent，可以帮你进行计算、文件操作、信息查询等任务。";
    }

    private String extractObservedData(String message) {
        int idx = message.indexOf("Observation:");
        if (idx >= 0) {
            String data = message.substring(idx + 13);
            int endIdx = data.indexOf("\n\n");
            if (endIdx >= 0) data = data.substring(0, endIdx);
            return data.trim();
        }
        return "";
    }

    private Response parseResponse(String thought, List<ToolDef> tools) {
        Matcher m = TOOL_PATTERN.matcher(thought);
        if (m.find()) {
            String toolName = m.group(1);
            String args = m.group(2) != null ? m.group(2).trim() : "";
            return Response.toolCall(toolName, args);
        }
        int idx = thought.indexOf("FINAL:");
        String text = idx >= 0 ? thought.substring(idx + 6).trim() : thought;
        return Response.text(text);
    }

    private boolean containsMath(String text) {
        return text.matches(".*\\d+\\s*[+\\-*/].*") || text.contains("计算");
    }

    private String extractExpression(String text) {
        text = text.replaceAll(".*?计算", "").trim();
        Matcher m = Pattern.compile("([\\d\\s+\\-*/().]+)").matcher(text);
        if (m.find()) {
            return m.group(1).replace("×", "*").replace("÷", "/").trim();
        }
        return text;
    }

    private String extractFilename(String text) {
        Matcher m = Pattern.compile("([\\w\\-]+\\.\\w+)").matcher(text);
        if (m.find()) return m.group(1);
        return "output.txt";
    }

    private String extractContent(String text) {
        Matcher m = Pattern.compile("[「『\"](.+?)[」』\"]").matcher(text);
        if (m.find()) return m.group(1);
        return "Hello from Java Agent!";
    }

    private String extractCity(String text) {
        String[] cities = {"北京", "上海", "深圳", "杭州", "成都", "广州", "武汉", "南京"};
        for (String city : cities) {
            if (text.contains(city)) return city;
        }
        return "北京";
    }

    private String extractSearchQuery(String text) {
        return text.replaceAll(".*?搜索\\s*", "").replaceAll("\\s*关于|的|最新|信息\\s*", "").trim();
    }
}
