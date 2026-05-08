package com.agent.tool;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class ToolDef {
    private final String name;
    private final String description;
    private final Object instance;
    private final Method method;
    private final String[] paramNames;

    public ToolDef(String name, String description, Object instance, Method method) {
        this.name = name;
        this.description = description;
        this.instance = instance;
        this.method = method;
        Parameter[] params = method.getParameters();
        this.paramNames = new String[params.length];
        for (int i = 0; i < params.length; i++) {
            this.paramNames[i] = params[i].getName();
        }
    }

    public ToolResult invoke(Object... args) {
        try {
            return (ToolResult) method.invoke(instance, args);
        } catch (Exception e) {
            Throwable cause = e.getCause();
            String msg = cause != null ? cause.getMessage() : e.getMessage();
            return ToolResult.error("Tool execution error: " + msg);
        }
    }

    public String toPromptString() {
        StringBuilder sb = new StringBuilder();
        sb.append("- ").append(name).append(": ").append(description);
        if (paramNames.length > 0) {
            sb.append(" Parameters: ");
            for (int i = 0; i < paramNames.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(paramNames[i]);
            }
        }
        return sb.toString();
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int paramCount() { return paramNames.length; }
}
