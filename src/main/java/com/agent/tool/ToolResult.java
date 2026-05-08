package com.agent.tool;

public class ToolResult {
    private final boolean success;
    private final String data;
    private final String error;

    private ToolResult(boolean success, String data, String error) {
        this.success = success;
        this.data = data;
        this.error = error;
    }

    public static ToolResult success(String data) {
        return new ToolResult(true, data, null);
    }

    public static ToolResult error(String error) {
        return new ToolResult(false, null, error);
    }

    public boolean isSuccess() { return success; }
    public String getData() { return data; }
    public String getError() { return error; }

    @Override
    public String toString() {
        return success ? "SUCCESS: " + data : "ERROR: " + error;
    }
}
