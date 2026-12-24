package com.pos.model;

import com.pos.domain.PaymentType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double subTotal;
    private double discountAmount;
    private double totalAmount;
    private String note;

    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;

    private String status;
    private Long branchId;
    private Long cashierId;
    private String cashierName;
    private Long customerId;
    private String customerName;
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();
}
