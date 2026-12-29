package com.example.creditservice;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreditControllerTest {
    private final CreditRepository repository = mock(CreditRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    private final CreditController controller =
            new CreditController(repository, kafka, JsonMapper.shared());

    @Test
    void savesAPendingRequest() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        var credit = controller.submit("client1", new CreditController.NewCredit(BigDecimal.TEN, 12));
        assertEquals("PENDING", credit.getStatus());
        assertEquals("client1", credit.getClientId());
    }

    @Test
    void refusesANegativeAmount() {
        var body = new CreditController.NewCredit(BigDecimal.valueOf(-1), 12);
        assertThrows(ResponseStatusException.class, () -> controller.submit("client1", body));
        verifyNoInteractions(repository);
    }

    @Test
    void refusesASecondDecision() {
        var credit = new CreditRequest();
        credit.setStatus("ACCEPTED");
        when(repository.findById("CR-1")).thenReturn(Optional.of(credit));
        var decision = new CreditController.Decision(false, "Too late");
        assertThrows(ResponseStatusException.class, () -> controller.decide("CR-1", decision));
    }
}
