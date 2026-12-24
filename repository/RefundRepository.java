package com.pos.repository;

import com.pos.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByBranchIdOrderByCreatedAtDesc(Long branchId);

    List<Refund> findByCashierIdOrderByCreatedAtDesc(Long cashierId);

    List<Refund> findByShiftId(Long shiftId);

    @Query("select coalesce(sum(r.amount), 0.0) from Refund r where r.branchId = :branchId and r.createdAt between :start and :end")
    Double sumByBranch(@Param("branchId") Long branchId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
