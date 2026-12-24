package com.pos.model;

import com.pos.domain.StoreStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String description;
    private String storeType;
    private String address;
    private String phone;
    private String email;

    @Enumerated(EnumType.STRING)
    private StoreStatus status;

    private Long adminId;
    private LocalDateTime createdAt;
}
