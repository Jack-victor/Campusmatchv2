package com.example.campusmatch.models;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private String id;
    private String senderId;
    private String text;
    private String timestamp;   // chuỗi hiển thị "HH:mm"
    private boolean isSentByMe;
    private long createdAt;     // mốc thời gian (ms) dùng để sắp xếp và hiển thị ngày

    public ChatMessage() {
    }

    public ChatMessage(String id, String senderId, String text, String timestamp, boolean isSentByMe) {
        this(id, senderId, text, timestamp, isSentByMe, System.currentTimeMillis());
    }

    public ChatMessage(String id, String senderId, String text, String timestamp, boolean isSentByMe, long createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.text = text;
        this.timestamp = timestamp;
        this.isSentByMe = isSentByMe;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getText() {
        return text;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public boolean isSentByMe() {
        return isSentByMe;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
