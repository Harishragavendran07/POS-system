package com.pos.controller;

import com.pos.config.CurrentUser;
import com.pos.domain.UserRole;
import com.pos.model.Branch;
import com.pos.model.User;
import com.pos.repository.BranchRepository;
import com.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    @PostMapping
    public User create(@RequestBody User employee) {
        User boss = currentUser.get();

        if (userRepository.findByEmail(employee.getEmail()) != null) {
            throw new RuntimeException("Email is already registered");
        }
        if (employee.getRole() == UserRole.ROLE_ADMIN || employee.getRole() == UserRole.ROLE_STORE_ADMIN) {
            throw new RuntimeException("This role is not allowed");
        }

        employee.setId(null);
        employee.setStoreId(boss.getStoreId());
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        employee.setCreatedAt(LocalDateTime.now());

        if (boss.getRole() == UserRole.ROLE_BRANCH_MANAGER) {
            employee.setBranchId(boss.getBranchId());
            employee.setRole(UserRole.ROLE_BRANCH_CASHIER);
        }

        User saved = userRepository.save(employee);

        if (saved.getRole() == UserRole.ROLE_BRANCH_MANAGER && saved.getBranchId() != null) {
            Branch branch = branchRepository.findById(saved.getBranchId()).orElse(null);
            if (branch != null) {
                branch.setManagerId(saved.getId());
                branchRepository.save(branch);
            }
        }

        return saved;
    }

    @GetMapping("/store/{storeId}")
    public List<User> getByStore(@PathVariable Long storeId) {
        List<User> employees = new ArrayList<>();
        for (User user : userRepository.findByStoreId(storeId)) {
            if (user.getRole() != UserRole.ROLE_STORE_ADMIN) {
                employees.add(user);
            }
        }
        return employees;
    }

    @GetMapping("/branch/{branchId}")
    public List<User> getByBranch(@PathVariable Long branchId) {
        return userRepository.findByBranchId(branchId);
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User data) {
        User employee = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Employee not found"));
        employee.setFullName(data.getFullName());
        employee.setPhone(data.getPhone());
        if (data.getBranchId() != null) {
            employee.setBranchId(data.getBranchId());
        }
        if (data.getPassword() != null && !data.getPassword().isBlank()) {
            employee.setPassword(passwordEncoder.encode(data.getPassword()));
        }
        return userRepository.save(employee);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        return Map.of("message", "Employee deleted");
    }
}
