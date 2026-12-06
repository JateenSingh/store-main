package com.example.store.controller;

import com.example.store.dto.CustomerDTO;
import com.example.store.entity.Customer;
import com.example.store.mapper.CustomerMapper;
import com.example.store.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private static final char LIKE_ESCAPE = '!';

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    /**
     * Returns all customers or, when {@code name} is supplied, the customers where one of the words in their name
     * contains {@code name} as a case-insensitive substring.
     */
    @GetMapping
    public List<CustomerDTO> getCustomers(@RequestParam(required = false) String name) {
        if (name == null) {
            return customerMapper.customersToCustomerDTOs(customerRepository.findAll());
        }

        String fragment = name.strip();
        if (fragment.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name must not be blank");
        }
        if (fragment.chars().anyMatch(Character::isWhitespace)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "name must be a single word fragment without whitespace");
        }
        return customerMapper.customersToCustomerDTOs(customerRepository.findByNameLike(toLikePattern(fragment)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDTO createCustomer(@RequestBody Customer customer) {
        return customerMapper.customerToCustomerDTO(customerRepository.save(customer));
    }

    private static String toLikePattern(String fragment) {
        StringBuilder pattern = new StringBuilder("%");
        for (char c : fragment.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '%' || c == '_' || c == LIKE_ESCAPE) {
                pattern.append(LIKE_ESCAPE);
            }
            pattern.append(c);
        }
        return pattern.append('%').toString();
    }
}
