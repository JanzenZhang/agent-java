package com.agent.core;

import java.util.ArrayList;
import java.util.List;

public class Memory {
    private final List<Message> messages = new ArrayList<>();
    private final int maxMessages;

    public Memory(int maxMessages) {
        this.maxMessages = maxMessages;
    }

    public void add(String role, String content) {
        messages.add(new Message(role, content));
        trim();
    }

    private void trim() {
        while (messages.size() > maxMessages) {
            messages.remove(0);
        }
    }

    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }

    public String buildContext() {
        if (messages.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Message msg : messages) {
            sb.append(msg.role).append(": ").append(msg.content).append("\n");
        }
        return sb.toString();
    }

    public void clear() {
        messages.clear();
    }

    public record Message(String role, String content) {}
}
