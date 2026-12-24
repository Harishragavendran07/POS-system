package com.pos.repository;

import com.pos.model.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    Shift findFirstByCashierIdAndEndTimeIsNullOrderByStartTimeDesc(Long cashierId);

    List<Shift> findByCashierIdOrderByStartTimeDesc(Long cashierId);

    List<Shift> findByBranchIdOrderByStartTimeDesc(Long branchId);
}
