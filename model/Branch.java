package com.pos.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String phone;
    private String email;
    private String workingDays;
    private String openTime;
    private String closeTime;
    private Long storeId;
    private Long managerId;
    private LocalDateTime createdAt;
}
