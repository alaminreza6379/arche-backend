package com.arche.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class RevenueCatEvent {
    @JsonProperty("api_version")
    private String apiVersion;
    private EventDetail event;

    @Data
    public static class EventDetail {
        @JsonProperty("app_user_id")
        private String appUserId;
        private String type;
        @JsonProperty("entitlement_ids")
        private List<String> entitlementIds;
        @JsonProperty("product_id")
        private String productId;
        @JsonProperty("expiration_at_ms")
        private Long expirationAtMs;
    }
}
