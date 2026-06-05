package com.medical.kg.agent.tool;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ToolRegistry {

    private final Map<String, AgentTool> tools = new ConcurrentHashMap<>();

    public ToolRegistry(DiseaseQATool diseaseQATool,
                        DrugQATool drugQATool,
                        SymptomQATool symptomQATool,
                        FoodQATool foodQATool,
                        CheckQATool checkQATool) {
        register("DiseaseQA", diseaseQATool);
        register("DrugQA", drugQATool);
        register("SymptomQA", symptomQATool);
        register("FoodQA", foodQATool);
        register("CheckQA", checkQATool);
    }

    public void register(String name, AgentTool tool) {
        tools.put(name, tool);
    }

    public AgentTool getTool(String name) {
        return tools.get(name);
    }

    public Map<String, AgentTool> getAllTools() {
        return tools;
    }

    public boolean hasTool(String name) {
        return tools.containsKey(name);
    }
}
