package com.pos.controller;

import com.pos.model.Inventory;
import com.pos.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    @PostMapping
    public Inventory create(@RequestBody Inventory data) {
        Inventory inventory = inventoryRepository.findByBranchIdAndProductId(data.getBranchId(), data.getProductId());
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setBranchId(data.getBranchId());
            inventory.setProductId(data.getProductId());
        }
        inventory.setQuantity(data.getQuantity());
        inventory.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    @GetMapping("/branch/{branchId}")
    public List<Inventory> getByBranch(@PathVariable Long branchId) {
        return inventoryRepository.findByBranchId(branchId);
    }

    @PutMapping("/{id}")
    public Inventory update(@PathVariable Long id, @RequestBody Inventory data) {
        Inventory inventory = inventoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Inventory not found"));
        inventory.setQuantity(data.getQuantity());
        inventory.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        inventoryRepository.deleteById(id);
        return Map.of("message", "Inventory deleted");
    }
}
