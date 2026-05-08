package com.agent.tool.impl;

import com.agent.tool.Tool;
import com.agent.tool.ToolResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeTool {

    @Tool(name = "get_datetime", description = "获取当前日期和时间")
    public ToolResult getDateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss EEEE");
        return ToolResult.success(now.format(fmt));
    }
}
