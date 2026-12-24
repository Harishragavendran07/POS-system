package com.pos.controller;

import com.pos.model.Customer;
import com.pos.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;

    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        customer.setId(null);
        customer.setCreatedAt(LocalDateTime.now());
        return customerRepository.save(customer);
    }

    @GetMapping
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @GetMapping("/search")
    public List<Customer> search(@RequestParam String q) {
        return customerRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(q, q);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @RequestBody Customer data) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setFullName(data.getFullName());
        customer.setEmail(data.getEmail());
        customer.setPhone(data.getPhone());
        return customerRepository.save(customer);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return Map.of("message", "Customer deleted");
    }
}
