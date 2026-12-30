
package com.booking.service_booking.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.model.Customer;
import com.booking.service_booking.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // TEST 1: Register customer successfully

    @Test
    void shouldRegisterCustomerSuccessfully() {

        Customer customer = new Customer();
        customer.setName("Rahul");
        customer.setEmail("rahul@gmail.com");
        customer.setPhone("9876543210");

        when(customerRepository.save(customer))
                .thenReturn(customer);

        Customer response = customerService.registerCustomer(customer);

        assertNotNull(response);
        assertEquals("Rahul", response.getName());
        assertEquals("rahul@gmail.com", response.getEmail());
        assertEquals("9876543210", response.getPhone());

        verify(customerRepository).save(customer);
    }

    // TEST 2: Retrieve customer by ID

    @Test
    void shouldGetCustomerByIdSuccessfully() {

        Customer customer = new Customer();
        customer.setName("Rahul");
        customer.setEmail("rahul@gmail.com");
        customer.setPhone("9876543210");

        when(customerRepository.findById(1))
                .thenReturn(Optional.of(customer));

        Customer response = customerService.getCustomerById(1);

        assertNotNull(response);
        assertEquals("Rahul", response.getName());
        assertEquals("rahul@gmail.com", response.getEmail());

        verify(customerRepository).findById(1);
    }

    // TEST 3: Retrieve all customers

    @Test
    void shouldGetAllCustomersSuccessfully() {

        Customer customer1 = new Customer();
        customer1.setName("Rahul");
        customer1.setEmail("rahul@gmail.com");
        customer1.setPhone("9876543210");

        Customer customer2 = new Customer();
        customer2.setName("Arjun");
        customer2.setEmail("arjun@gmail.com");
        customer2.setPhone("9876543211");

        when(customerRepository.findAll())
                .thenReturn(List.of(customer1, customer2));

        List<Customer> response = customerService.getAllCustomers();

        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals("Rahul", response.get(0).getName());
        assertEquals("Arjun", response.get(1).getName());

        verify(customerRepository).findAll();
    }

    // TEST 4: Customer not found

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        when(customerRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerById(999));

        verify(customerRepository).findById(999);
    }
}
