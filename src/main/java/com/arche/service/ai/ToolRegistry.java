package com.arche.service.ai;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolRegistry {

    private final Map<String, ArcheTool> tools = new HashMap<>();

    public ToolRegistry(List<ArcheTool> toolList) {
        toolList.forEach(tool -> tools.put(tool.getName(), tool));
    }

    public ArcheTool getTool(String name) {
        return tools.get(name);
    }

    public Map<String, ArcheTool> getAllTools() {
        return tools;
    }
}
