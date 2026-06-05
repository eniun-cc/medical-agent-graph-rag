package com.medical.kg.agent.tool;

/**
 * Agent工具抽象基类
 */
public abstract class AgentTool {

    /**
     * 执行工具，返回结果文本
     */
    public abstract String execute(String input);
}
