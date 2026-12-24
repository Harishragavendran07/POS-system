package com.pos.controller;

import com.pos.config.CurrentUser;
import com.pos.model.Branch;
import com.pos.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchRepository branchRepository;
    private final CurrentUser currentUser;

    @PostMapping
    public Branch create(@RequestBody Branch branch) {
        branch.setId(null);
        branch.setStoreId(currentUser.get().getStoreId());
        branch.setCreatedAt(LocalDateTime.now());
        return branchRepository.save(branch);
    }

    @GetMapping("/store/{storeId}")
    public List<Branch> getByStore(@PathVariable Long storeId) {
        return branchRepository.findByStoreId(storeId);
    }

    @GetMapping("/{id}")
    public Branch getById(@PathVariable Long id) {
        return branchRepository.findById(id).orElseThrow(() -> new RuntimeException("Branch not found"));
    }

    @PutMapping("/{id}")
    public Branch update(@PathVariable Long id, @RequestBody Branch data) {
        Branch branch = getById(id);
        branch.setName(data.getName());
        branch.setAddress(data.getAddress());
        branch.setPhone(data.getPhone());
        branch.setEmail(data.getEmail());
        branch.setWorkingDays(data.getWorkingDays());
        branch.setOpenTime(data.getOpenTime());
        branch.setCloseTime(data.getCloseTime());
        return branchRepository.save(branch);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        branchRepository.deleteById(id);
        return Map.of("message", "Branch deleted");
    }
}
