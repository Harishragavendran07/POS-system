package com.pos.controller;

import com.pos.dto.ShiftSummary;
import com.pos.model.Shift;
import com.pos.repository.ShiftRepository;
import com.pos.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;
    private final ShiftRepository shiftRepository;

    @PostMapping("/start")
    public Shift start() {
        return shiftService.startShift();
    }

    @PatchMapping("/end")
    public ShiftSummary end() {
        return shiftService.endShift();
    }

    @GetMapping("/current")
    public ShiftSummary current() {
        return shiftService.currentShift();
    }

    @GetMapping("/{id}")
    public ShiftSummary getById(@PathVariable Long id) {
        return shiftService.shiftById(id);
    }

    @GetMapping("/cashier/{cashierId}")
    public List<Shift> getByCashier(@PathVariable Long cashierId) {
        return shiftRepository.findByCashierIdOrderByStartTimeDesc(cashierId);
    }

    @GetMapping("/branch/{branchId}")
    public List<Shift> getByBranch(@PathVariable Long branchId) {
        return shiftRepository.findByBranchIdOrderByStartTimeDesc(branchId);
    }
}
