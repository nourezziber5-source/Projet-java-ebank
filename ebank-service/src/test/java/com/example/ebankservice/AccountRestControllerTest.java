package com.example.ebankservice;

import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountRestControllerTest {
    private final BankAccountRepository repository = mock(BankAccountRepository.class);
    private final AccountRestController controller =
            new AccountRestController(repository, new CustomerClientFallback());

    @Test
    void usesTheFallbackCustomer() {
        var account = new BankAccount("a1", Instant.now(), 100, "CURRENT-ACCOUNT", 1L, null);
        when(repository.findById("a1")).thenReturn(Optional.of(account));
        assertEquals("Not available", controller.byId("a1").getCustomer().name());
    }

    @Test
    void rejectsAnUnknownAccount() {
        when(repository.findById("x")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> controller.byId("x"));
    }
}
