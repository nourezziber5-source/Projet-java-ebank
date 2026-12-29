package com.example.notificationservice;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationControllerTest {
    private final NotificationRepository repository = mock(NotificationRepository.class);
    private final NotificationController controller =
            new NotificationController(repository, JsonMapper.shared());

    private String event(String type) {
        return "{\"eventId\":\"e1\",\"type\":\"" + type
                + "\",\"reference\":\"CR-1\",\"clientId\":\"c1\"}";
    }

    @Test
    void storesADecision() {
        controller.consume(event("ACCEPTED"));
        verify(repository).save(new Notification("e1", "c1", "Credit request CR-1: ACCEPTED"));
    }

    @Test
    void ignoresCreationEvents() {
        controller.consume(event("CREATED"));
        verify(repository, never()).save(any());
    }
}
