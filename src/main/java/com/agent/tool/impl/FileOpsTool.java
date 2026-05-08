package com.agent.tool.impl;

import com.agent.tool.Tool;
import com.agent.tool.ToolResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileOpsTool {

    private static final String BASE_DIR = System.getProperty("user.dir");

    @Tool(name = "write_file", description = "写入文件内容，参数: filename(文件名), content(内容)")
    public ToolResult writeFile(String filename, String content) {
        try {
            Path path = Paths.get(BASE_DIR, filename);
            Files.writeString(path, content);
            return ToolResult.success("文件已写入: " + path + " (" + content.length() + " 字符)");
        } catch (IOException e) {
            return ToolResult.error("写入文件失败: " + e.getMessage());
        }
    }

    @Tool(name = "read_file", description = "读取文件内容，参数: filename(文件名)")
    public ToolResult readFile(String filename) {
        try {
            Path path = Paths.get(BASE_DIR, filename);
            if (!Files.exists(path)) {
                return ToolResult.error("文件不存在: " + filename);
            }
            String content = Files.readString(path);
            return ToolResult.success("文件内容:\n" + content);
        } catch (IOException e) {
            return ToolResult.error("读取文件失败: " + e.getMessage());
        }
    }
}
