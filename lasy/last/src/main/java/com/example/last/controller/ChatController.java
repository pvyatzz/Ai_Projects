package com.example.last.controller;

import com.example.last.dto.ChatRequest;
import com.example.last.dto.ChatResponse;
import com.example.last.service.ConversationMemoryService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class ChatController {

    private final ChatClient chatClient;
    private final ConversationMemoryService memoryService;

    @Value("${app.chat.system-prompt:You are a helpful assistant. Keep responses concise and practical.}")
    private String systemPrompt;

    @Autowired
    public ChatController(ChatClient chatClient, ConversationMemoryService memoryService) {
        this.chatClient = chatClient;
        this.memoryService = memoryService;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "message is required");
        }

        String sessionId = memoryService.ensureSession(request.sessionId());
        String history = memoryService.buildHistory(sessionId);

        String mergedPrompt = String.format(
                "%s\n\nConversation so far:\n%s\nUser: %s\nAssistant:",
                systemPrompt,
                history.isBlank() ? "(no prior messages)" : history,
                Objects.requireNonNull(request.message()));

        Prompt prompt = new Prompt(mergedPrompt);
        String reply = chatClient.prompt(prompt).call().content();

        memoryService.addExchange(sessionId, request.message(), reply);
        return new ChatResponse(sessionId, reply);
    }
}

