package com.pos.dto;

import com.pos.model.Orders;
import com.pos.model.Refund;
import com.pos.model.Shift;

import java.util.List;

public record ShiftSummary(
        Shift shift,
        int totalOrders,
        double totalSales,
        double totalRefunds,
        double netSales,
        List<PaymentSummary> payments,
        List<TopProduct> topProducts,
        List<Orders> recentOrders,
        List<Refund> refunds) {

    public record PaymentSummary(String type, double total, int count, double percent) {
    }

    public record TopProduct(String name, int quantity, double price) {
    }
}
