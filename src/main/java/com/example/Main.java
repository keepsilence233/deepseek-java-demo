package com.example;

/**
 * 运行方式：
 *   export DEEPSEEK_API_KEY=sk-...
 *   mvn compile exec:java
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("===== 1. 基础对话 =====");
        BasicDemo.run();

        System.out.println("\n===== 2. 流式输出 =====");
        StreamingDemo.run();

        System.out.println("\n===== 3. 多轮对话 =====");
        ConversationDemo.run();

        System.out.println("\n===== 4. Tool Use（工具调用）=====");
        ToolUseDemo.run();
    }
}
