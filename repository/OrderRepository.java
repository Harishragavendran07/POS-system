package com.pos.repository;

import com.pos.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long> {

    List<Orders> findByBranchIdOrderByCreatedAtDesc(Long branchId);

    List<Orders> findByCashierIdOrderByCreatedAtDesc(Long cashierId);

    List<Orders> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Orders> findTop5ByBranchIdOrderByCreatedAtDesc(Long branchId);

    List<Orders> findByBranchIdAndCreatedAtBetween(Long branchId, LocalDateTime start, LocalDateTime end);

    List<Orders> findByCashierIdAndCreatedAtBetween(Long cashierId, LocalDateTime start, LocalDateTime end);

    long countByBranchIdAndCreatedAtBetween(Long branchId, LocalDateTime start, LocalDateTime end);

    @Query("select coalesce(sum(o.totalAmount), 0.0) from Orders o where o.branchId = :branchId and o.createdAt between :start and :end")
    Double sumByBranch(@Param("branchId") Long branchId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
