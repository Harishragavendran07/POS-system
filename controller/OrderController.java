package com.pos.controller;

import com.pos.dto.OrderRequest;
import com.pos.model.Orders;
import com.pos.repository.OrderRepository;
import com.pos.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @PostMapping
    public Orders create(@RequestBody OrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public Orders getById(@PathVariable Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @GetMapping("/branch/{branchId}")
    public List<Orders> getByBranch(@PathVariable Long branchId) {
        return orderRepository.findByBranchIdOrderByCreatedAtDesc(branchId);
    }

    @GetMapping("/branch/{branchId}/today")
    public List<Orders> getToday(@PathVariable Long branchId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        return orderRepository.findByBranchIdAndCreatedAtBetween(branchId, start, start.plusDays(1));
    }

    @GetMapping("/branch/{branchId}/recent")
    public List<Orders> getRecent(@PathVariable Long branchId) {
        return orderRepository.findTop5ByBranchIdOrderByCreatedAtDesc(branchId);
    }

    @GetMapping("/cashier/{cashierId}")
    public List<Orders> getByCashier(@PathVariable Long cashierId) {
        return orderRepository.findByCashierIdOrderByCreatedAtDesc(cashierId);
    }

    @GetMapping("/customer/{customerId}")
    public List<Orders> getByCustomer(@PathVariable Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
