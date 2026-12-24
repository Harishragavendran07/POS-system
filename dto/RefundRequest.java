package com.pos.dto;

public record RefundRequest(Long orderId, String reason) {
}
