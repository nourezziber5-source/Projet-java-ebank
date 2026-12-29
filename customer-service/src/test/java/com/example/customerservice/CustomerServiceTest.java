package com.example.customerservice;

import com.example.customerservice.entities.Customer;
import com.example.customerservice.repository.CustomerRepository;
import com.example.customerservice.service.CustomerService;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CustomerService service = new CustomerService(repository);

    @Test
    void returnsAnExistingCustomer() {
        var customer = new Customer(1L, "Imane", "imane@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(customer));
        assertEquals(customer, service.findCustomerById(1L));
    }

    @Test
    void rejectsAnUnknownCustomer() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.findCustomerById(9L));
    }
}
