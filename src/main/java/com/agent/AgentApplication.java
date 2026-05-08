package com.agent;

import com.agent.demo.AgentDemo;

public class AgentApplication {
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║        Java AI Agent - 能力演示项目                  ║");
        System.out.println("║        ReAct Pattern + Tool Calling + Memory          ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        AgentDemo demo = new AgentDemo();
        demo.runAllDemos();
    }
}
