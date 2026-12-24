package com.pos.service;

import com.pos.config.CurrentUser;
import com.pos.dto.RefundRequest;
import com.pos.model.Orders;
import com.pos.model.Refund;
import com.pos.model.Shift;
import com.pos.model.User;
import com.pos.repository.OrderRepository;
import com.pos.repository.RefundRepository;
import com.pos.repository.ShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final ShiftRepository shiftRepository;
    private final CurrentUser currentUser;

    public Refund createRefund(RefundRequest request) {
        User cashier = currentUser.get();
        Orders order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("REFUNDED".equals(order.getStatus())) {
            throw new RuntimeException("This order is already refunded");
        }

        Shift shift = shiftRepository.findFirstByCashierIdAndEndTimeIsNullOrderByStartTimeDesc(cashier.getId());

        Refund refund = new Refund();
        refund.setOrderId(order.getId());
        refund.setReason(request.reason());
        refund.setAmount(order.getTotalAmount());
        refund.setPaymentType(order.getPaymentType());
        refund.setCashierId(cashier.getId());
        refund.setCashierName(cashier.getFullName());
        refund.setBranchId(cashier.getBranchId());
        refund.setCreatedAt(LocalDateTime.now());
        if (shift != null) {
            refund.setShiftId(shift.getId());
        }

        order.setStatus("REFUNDED");
        orderRepository.save(order);

        return refundRepository.save(refund);
    }
}
