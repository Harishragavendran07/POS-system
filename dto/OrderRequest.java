package com.pos.dto;

import com.pos.domain.PaymentType;

import java.util.List;

public record OrderRequest(Long customerId, double discountPercent, String note, PaymentType paymentType, List<Item> items) {

    public record Item(Long productId, int quantity) {
    }
}
