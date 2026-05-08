package com.agent.core;

public class AgentConfig {
    private final int maxIterations;
    private final int memorySize;
    private final boolean verbose;

    public AgentConfig(int maxIterations, int memorySize, boolean verbose) {
        this.maxIterations = maxIterations;
        this.memorySize = memorySize;
        this.verbose = verbose;
    }

    public static AgentConfig defaultConfig() {
        return new AgentConfig(10, 20, true);
    }

    public int getMaxIterations() { return maxIterations; }
    public int getMemorySize() { return memorySize; }
    public boolean isVerbose() { return verbose; }
}
