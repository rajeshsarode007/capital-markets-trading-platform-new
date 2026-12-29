package com.rajesh.capitalmarkets.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CreateCustomerRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateCustomerRequest(
                "Rahul Sharma",
                "rahul@example.com",
                "9876543210"
        );
    }

    @Test
    void shouldCreateCustomer() {

        Customer customer = new Customer(
                request.fullName(),
                request.email(),
                request.phone()
        );

        when(customerRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        Customer result = customerService.createCustomer(request);

        assertEquals("Rahul Sharma", result.getFullName());
        assertEquals("rahul@example.com", result.getEmail());

        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(customerRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldReturnAllCustomers() {

        when(customerRepository.findAll())
                .thenReturn(List.of(
                        new Customer("Rahul", "rahul@example.com", "9876543210")
                ));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnCustomerById() {

        Customer customer = new Customer(
                "Rahul",
                "rahul@example.com",
                "9876543210"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertEquals("Rahul", result.getFullName());
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerById(999L)
        );
    }

    @Test
    void shouldUpdateCustomer() {

        Customer customer = new Customer(
                "Rahul",
                "rahul@example.com",
                "9876543210"
        );

        CreateCustomerRequest updateRequest =
                new CreateCustomerRequest(
                        "Rahul Sharma",
                        "rahul.sharma@example.com",
                        "9999999999"
                );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByEmail(
                "rahul.sharma@example.com"))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result =
                customerService.updateCustomer(1L, updateRequest);

        assertEquals("Rahul Sharma", result.getFullName());
        assertEquals("rahul.sharma@example.com", result.getEmail());
        assertEquals("9999999999", result.getPhone());
    }

    @Test
    void shouldDeleteCustomer() {

        Customer customer = new Customer(
                "Rahul",
                "rahul@example.com",
                "9876543210"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }

}
