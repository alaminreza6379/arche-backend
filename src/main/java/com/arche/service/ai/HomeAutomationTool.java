package com.arche.service.ai;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HomeAutomationTool implements ArcheTool {

    @Override
    public String getName() {
        return "HOME_AUTOMATION";
    }

    @Override
    public String getDescription() {
        return "Controls smart home devices like lights, climate, and security.";
    }

    @Override
    public Map<String, Object> getParametersSchema() {
        return Map.of(
            "device", "String (e.g., lights, thermostat, lock)",
            "action", "String (e.g., turn_on, set_temp, lock)",
            "value", "String/Number (optional)"
        );
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        String device = (String) parameters.get("device");
        String action = (String) parameters.get("action");
        return String.format("Executing %s on %s. JARVIS system initialized.", action, device);
    }
}
