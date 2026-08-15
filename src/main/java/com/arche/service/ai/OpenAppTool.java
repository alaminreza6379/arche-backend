package com.arche.service.ai;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class OpenAppTool implements ArcheTool {

    @Override
    public String getName() {
        return "OPEN_APP";
    }

    @Override
    public String getDescription() {
        return "Opens a specific application on the device.";
    }

    @Override
    public Map<String, Object> getParametersSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("packageName", "String - The full package name of the app to open.");
        return schema;
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        String packageName = (String) parameters.get("packageName");
        return "{\"action\": \"OPEN_APP\", \"params\": {\"package\": \"" + packageName + "\"}}";
    }
}
