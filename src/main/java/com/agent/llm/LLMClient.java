package com.agent.llm;

import com.agent.tool.ToolDef;
import java.util.List;

public interface LLMClient {
    Response chat(String systemPrompt, String userMessage, List<ToolDef> tools);

    class Response {
        private final Type type;
        private final String content;
        private final String toolName;
        private final String toolArgs;

        public Response(Type type, String content, String toolName, String toolArgs) {
            this.type = type;
            this.content = content;
            this.toolName = toolName;
            this.toolArgs = toolArgs;
        }

        public static Response text(String content) {
            return new Response(Type.TEXT, content, null, null);
        }

        public static Response toolCall(String toolName, String toolArgs) {
            return new Response(Type.TOOL_CALL, null, toolName, toolArgs);
        }

        public Type getType() { return type; }
        public String getContent() { return content; }
        public String getToolName() { return toolName; }
        public String getToolArgs() { return toolArgs; }

        public enum Type { TEXT, TOOL_CALL }
    }
}
