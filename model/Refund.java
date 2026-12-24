package com.pos.model;

import com.pos.domain.PaymentType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private String reason;
    private double amount;

    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;

    private Long cashierId;
    private String cashierName;
    private Long branchId;
    private Long shiftId;
    private LocalDateTime createdAt;
}
