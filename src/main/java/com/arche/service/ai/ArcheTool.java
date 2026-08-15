package com.arche.service.ai;

import java.util.Map;

public interface ArcheTool {
    String getName();
    String getDescription();
    Map<String, Object> getParametersSchema();
    String execute(Map<String, Object> parameters);
}
