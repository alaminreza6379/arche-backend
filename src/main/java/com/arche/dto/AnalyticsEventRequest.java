package com.arche.dto;

import lombok.Data;
import java.util.Map;

@Data
public class AnalyticsEventRequest {
    private String name;
    private Map<String, Object> params;
}
