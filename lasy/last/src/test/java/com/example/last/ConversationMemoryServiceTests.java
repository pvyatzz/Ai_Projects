package com.example.last;

import com.example.last.service.ConversationMemoryService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversationMemoryServiceTests {

    @Test
    void createsSessionWhenMissing() {
        ConversationMemoryService service = new ConversationMemoryService();

        String sessionId = service.ensureSession(null);

        assertNotNull(sessionId);
        assertFalse(sessionId.isBlank());
    }

    @Test
    void keepsRecentExchangesInHistory() {
        ConversationMemoryService service = new ConversationMemoryService();
        String sessionId = service.ensureSession("demo-session");

        for (int i = 1; i <= 8; i++) {
            service.addExchange(sessionId, "q" + i, "a" + i);
        }

        String history = service.buildHistory(sessionId);

        assertFalse(history.contains("q1"));
        assertTrue(history.contains("q8"));
    }
}

