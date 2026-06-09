package com.example.last.service;

import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationMemoryService {

    private static final int MAX_EXCHANGES = 6;

    private final Map<String, Deque<Exchange>> memoryBySession = new ConcurrentHashMap<>();

    public String ensureSession(String requestedSessionId) {
        String sessionId = requestedSessionId;
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
        }
        memoryBySession.computeIfAbsent(sessionId, ignored -> new ArrayDeque<>());
        return sessionId;
    }

    public void addExchange(String sessionId, String userMessage, String assistantReply) {
        Deque<Exchange> exchanges = memoryBySession.computeIfAbsent(sessionId, ignored -> new ArrayDeque<>());
        exchanges.addLast(new Exchange(userMessage, assistantReply));

        while (exchanges.size() > MAX_EXCHANGES) {
            exchanges.removeFirst();
        }
    }

    public String buildHistory(String sessionId) {
        Deque<Exchange> exchanges = memoryBySession.get(sessionId);
        if (exchanges == null || exchanges.isEmpty()) {
            return "";
        }

        StringBuilder history = new StringBuilder();
        for (Exchange exchange : exchanges) {
            history.append("User: ").append(exchange.userMessage()).append('\n');
            history.append("Assistant: ").append(exchange.assistantReply()).append('\n');
        }
        return history.toString().trim();
    }

    private record Exchange(String userMessage, String assistantReply) {
    }


}

