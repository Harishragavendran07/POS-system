package com.pos.service;

import com.pos.config.CurrentUser;
import com.pos.dto.OrderRequest;
import com.pos.model.*;
import com.pos.repository.CustomerRepository;
import com.pos.repository.InventoryRepository;
import com.pos.repository.OrderRepository;
import com.pos.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final CurrentUser currentUser;

    public Orders createOrder(OrderRequest request) {
        User cashier = currentUser.get();
        if (cashier.getBranchId() == null) {
            throw new RuntimeException("This user is not linked to a branch");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Orders order = new Orders();
        order.setBranchId(cashier.getBranchId());
        order.setCashierId(cashier.getId());
        order.setCashierName(cashier.getFullName());
        order.setPaymentType(request.paymentType());
        order.setNote(request.note());
        order.setStatus("COMPLETED");
        order.setCreatedAt(LocalDateTime.now());

        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId()).orElse(null);
            if (customer != null) {
                order.setCustomerId(customer.getId());
                order.setCustomerName(customer.getFullName());
            }
        }

        List<OrderItem> items = new ArrayList<>();
        double subTotal = 0;

        for (OrderRequest.Item item : request.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(item.quantity());
            orderItem.setPrice(product.getSellingPrice());
            items.add(orderItem);

            subTotal += product.getSellingPrice() * item.quantity();
            reduceStock(cashier.getBranchId(), product.getId(), item.quantity());
        }

        double discount = subTotal * request.discountPercent() / 100;

        order.setItems(items);
        order.setSubTotal(subTotal);
        order.setDiscountAmount(discount);
        order.setTotalAmount(subTotal - discount);

        return orderRepository.save(order);
    }

    private void reduceStock(Long branchId, Long productId, int quantity) {
        Inventory inventory = inventoryRepository.findByBranchIdAndProductId(branchId, productId);
        if (inventory == null) {
            return;
        }
        int left = inventory.getQuantity() - quantity;
        if (left < 0) {
            left = 0;
        }
        inventory.setQuantity(left);
        inventory.setLastUpdated(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }
}
