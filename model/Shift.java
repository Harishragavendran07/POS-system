package com.pos.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "shifts")
@Data
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long cashierId;
    private String cashierName;
    private Long branchId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
