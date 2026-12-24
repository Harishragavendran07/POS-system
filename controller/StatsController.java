package com.pos.controller;

import com.pos.domain.StoreStatus;
import com.pos.model.Branch;
import com.pos.model.Inventory;
import com.pos.model.Orders;
import com.pos.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final OrderRepository orderRepository;
    private final RefundRepository refundRepository;
    private final InventoryRepository inventoryRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;

    @GetMapping("/branch/{branchId}")
    public Map<String, Object> branchStats(@PathVariable Long branchId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        int lowStockCount = 0;
        for (Inventory inventory : inventoryRepository.findByBranchId(branchId)) {
            if (inventory.getQuantity() < 10) {
                lowStockCount++;
            }
        }

        Map<String, Double> payments = new LinkedHashMap<>();
        for (Orders order : orderRepository.findByBranchIdAndCreatedAtBetween(branchId, start, end)) {
            String type = order.getPaymentType() == null ? "CASH" : order.getPaymentType().name();
            payments.merge(type, order.getTotalAmount(), Double::sum);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("todaySales", orderRepository.sumByBranch(branchId, start, end));
        stats.put("todayOrders", orderRepository.countByBranchIdAndCreatedAtBetween(branchId, start, end));
        stats.put("todayRefunds", refundRepository.sumByBranch(branchId, start, end));
        stats.put("lowStockCount", lowStockCount);
        stats.put("payments", payments);
        return stats;
    }

    @GetMapping("/store/{storeId}")
    public Map<String, Object> storeStats(@PathVariable Long storeId) {
        List<Branch> branches = branchRepository.findByStoreId(storeId);

        LocalDateTime allStart = LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime allEnd = LocalDateTime.now().plusDays(1);
        double totalSales = 0;
        for (Branch branch : branches) {
            totalSales += orderRepository.sumByBranch(branch.getId(), allStart, allEnd);
        }

        List<Map<String, Object>> salesTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            double sales = 0;
            for (Branch branch : branches) {
                sales += orderRepository.sumByBranch(branch.getId(), day.atStartOfDay(), day.plusDays(1).atStartOfDay());
            }
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", day.toString());
            point.put("sales", sales);
            salesTrend.add(point);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalSales", totalSales);
        stats.put("totalBranches", branches.size());
        stats.put("totalProducts", productRepository.countByStoreId(storeId));
        stats.put("totalEmployees", userRepository.findByStoreId(storeId).size() - 1);
        stats.put("salesTrend", salesTrend);
        return stats;
    }

    @GetMapping("/platform")
    public Map<String, Object> platformStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStores", storeRepository.count());
        stats.put("active", storeRepository.countByStatus(StoreStatus.ACTIVE));
        stats.put("pending", storeRepository.countByStatus(StoreStatus.PENDING));
        stats.put("blocked", storeRepository.countByStatus(StoreStatus.BLOCKED));
        return stats;
    }
}
