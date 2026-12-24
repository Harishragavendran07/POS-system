package com.pos.controller;

import com.pos.dto.RefundRequest;
import com.pos.model.Refund;
import com.pos.repository.RefundRepository;
import com.pos.service.RefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;
    private final RefundRepository refundRepository;

    @PostMapping
    public Refund create(@RequestBody RefundRequest request) {
        return refundService.createRefund(request);
    }

    @GetMapping("/branch/{branchId}")
    public List<Refund> getByBranch(@PathVariable Long branchId) {
        return refundRepository.findByBranchIdOrderByCreatedAtDesc(branchId);
    }

    @GetMapping("/cashier/{cashierId}")
    public List<Refund> getByCashier(@PathVariable Long cashierId) {
        return refundRepository.findByCashierIdOrderByCreatedAtDesc(cashierId);
    }

    @GetMapping("/shift/{shiftId}")
    public List<Refund> getByShift(@PathVariable Long shiftId) {
        return refundRepository.findByShiftId(shiftId);
    }
}
