package com.arche.service.ai;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WebsiteBuilderTool implements ArcheTool {

    @Override
    public String getName() {
        return "WEBSITE_BUILDER";
    }

    @Override
    public String getDescription() {
        return "Helps the user plan and build a website through a multi-step conversation.";
    }

    @Override
    public Map<String, Object> getParametersSchema() {
        return Map.of(
            "step", "String (IDENTIFY_TYPE, GENERATE_PLAN, SELECT_TIER, PUBLISH)",
            "type", "String (e.g., portfolio, e-commerce)",
            "tier", "String (FREE, PRO)"
        );
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        String step = (String) parameters.get("step");
        if ("IDENTIFY_TYPE".equals(step)) {
            return "Identifying website requirements. Waiting for user input on site type.";
        }
        return "Website building sequence engaged. Next step: " + step;
    }
}
