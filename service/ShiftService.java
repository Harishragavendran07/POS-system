package com.pos.service;

import com.pos.config.CurrentUser;
import com.pos.dto.ShiftSummary;
import com.pos.dto.ShiftSummary.PaymentSummary;
import com.pos.dto.ShiftSummary.TopProduct;
import com.pos.model.*;
import com.pos.repository.OrderRepository;
import com.pos.repository.RefundRepository;
import com.pos.repository.ShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final OrderRepository orderRepository;
    private final RefundRepository refundRepository;
    private final CurrentUser currentUser;

    public Shift startShift() {
        User cashier = currentUser.get();
        Shift running = shiftRepository.findFirstByCashierIdAndEndTimeIsNullOrderByStartTimeDesc(cashier.getId());
        if (running != null) {
            return running;
        }

        Shift shift = new Shift();
        shift.setCashierId(cashier.getId());
        shift.setCashierName(cashier.getFullName());
        shift.setBranchId(cashier.getBranchId());
        shift.setStartTime(LocalDateTime.now());
        return shiftRepository.save(shift);
    }

    public ShiftSummary endShift() {
        User cashier = currentUser.get();
        Shift shift = shiftRepository.findFirstByCashierIdAndEndTimeIsNullOrderByStartTimeDesc(cashier.getId());
        if (shift == null) {
            throw new RuntimeException("No running shift found");
        }
        shift.setEndTime(LocalDateTime.now());
        shiftRepository.save(shift);
        return summary(shift);
    }

    public ShiftSummary currentShift() {
        User cashier = currentUser.get();
        Shift shift = shiftRepository.findFirstByCashierIdAndEndTimeIsNullOrderByStartTimeDesc(cashier.getId());
        if (shift == null) {
            throw new RuntimeException("No running shift found");
        }
        return summary(shift);
    }

    public ShiftSummary shiftById(Long id) {
        Shift shift = shiftRepository.findById(id).orElseThrow(() -> new RuntimeException("Shift not found"));
        return summary(shift);
    }

    private ShiftSummary summary(Shift shift) {
        LocalDateTime end = shift.getEndTime() != null ? shift.getEndTime() : LocalDateTime.now();
        List<Orders> orders = orderRepository.findByCashierIdAndCreatedAtBetween(shift.getCashierId(), shift.getStartTime(), end);
        List<Refund> refunds = refundRepository.findByShiftId(shift.getId());

        double totalSales = 0;
        Map<String, Double> paymentTotals = new LinkedHashMap<>();
        Map<String, Integer> paymentCounts = new LinkedHashMap<>();
        Map<String, Integer> productQuantities = new LinkedHashMap<>();
        Map<String, Double> productPrices = new HashMap<>();

        for (Orders order : orders) {
            totalSales += order.getTotalAmount();
            String type = order.getPaymentType() == null ? "CASH" : order.getPaymentType().name();
            paymentTotals.merge(type, order.getTotalAmount(), Double::sum);
            paymentCounts.merge(type, 1, Integer::sum);

            for (OrderItem item : order.getItems()) {
                productQuantities.merge(item.getProductName(), item.getQuantity(), Integer::sum);
                productPrices.put(item.getProductName(), item.getPrice());
            }
        }

        double totalRefunds = 0;
        for (Refund refund : refunds) {
            totalRefunds += refund.getAmount();
        }

        List<PaymentSummary> payments = new ArrayList<>();
        for (String type : paymentTotals.keySet()) {
            double total = paymentTotals.get(type);
            double percent = totalSales == 0 ? 0 : total * 100 / totalSales;
            payments.add(new PaymentSummary(type, total, paymentCounts.get(type), percent));
        }

        List<TopProduct> topProducts = new ArrayList<>();
        for (String name : productQuantities.keySet()) {
            topProducts.add(new TopProduct(name, productQuantities.get(name), productPrices.get(name)));
        }
        topProducts.sort((a, b) -> b.quantity() - a.quantity());
        if (topProducts.size() > 5) {
            topProducts = new ArrayList<>(topProducts.subList(0, 5));
        }

        List<Orders> recentOrders = new ArrayList<>(orders);
        recentOrders.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        if (recentOrders.size() > 5) {
            recentOrders = new ArrayList<>(recentOrders.subList(0, 5));
        }

        return new ShiftSummary(shift, orders.size(), totalSales, totalRefunds, totalSales - totalRefunds,
                payments, topProducts, recentOrders, refunds);
    }
}
