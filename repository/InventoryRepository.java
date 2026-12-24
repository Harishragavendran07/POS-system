package com.pos.repository;

import com.pos.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByBranchId(Long branchId);

    Inventory findByBranchIdAndProductId(Long branchId, Long productId);
}
