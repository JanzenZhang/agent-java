package com.agent.core;

import com.agent.tool.Tool;
import com.agent.tool.ToolDef;

import java.lang.reflect.Method;
import java.util.*;

public class ToolRegistry {
    private final Map<String, ToolDef> tools = new LinkedHashMap<>();

    public void register(Object toolInstance) {
        for (Method method : toolInstance.getClass().getDeclaredMethods()) {
            Tool annotation = method.getAnnotation(Tool.class);
            if (annotation != null) {
                ToolDef def = new ToolDef(annotation.name(), annotation.description(), toolInstance, method);
                tools.put(annotation.name(), def);
            }
        }
    }

    public ToolDef get(String name) {
        return tools.get(name);
    }

    public Collection<ToolDef> listAll() {
        return tools.values();
    }

    public String buildToolsPrompt() {
        StringBuilder sb = new StringBuilder("Available tools:\n");
        for (ToolDef tool : tools.values()) {
            sb.append(tool.toPromptString()).append("\n");
        }
        return sb.toString();
    }
}
