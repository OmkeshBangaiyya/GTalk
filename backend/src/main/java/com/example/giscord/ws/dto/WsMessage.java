package com.example.giscord.ws.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

// TODO: obtain userId from jwt
@JsonInclude(JsonInclude.Include.ALWAYS)
public class WsMessage {

    private String type;
    private Long channelId;
    private Object payload;
    @JsonProperty("userId")
    private Long userId;
    @JsonProperty("username")
    private String username;

    public WsMessage() {}

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getChannelId() {
        return channelId;
    }

    public void setChannelId(Long channelId) {
        this.channelId = channelId;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    public Long getUserId() { return userId; }

    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }
}


