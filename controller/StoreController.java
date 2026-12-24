package com.pos.controller;

import com.pos.config.CurrentUser;
import com.pos.domain.StoreStatus;
import com.pos.model.Store;
import com.pos.model.User;
import com.pos.repository.StoreRepository;
import com.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    @PostMapping
    public Store create(@RequestBody Store store) {
        User owner = currentUser.get();
        store.setId(null);
        store.setAdminId(owner.getId());
        store.setStatus(StoreStatus.PENDING);
        store.setCreatedAt(LocalDateTime.now());
        Store saved = storeRepository.save(store);

        owner.setStoreId(saved.getId());
        userRepository.save(owner);
        return saved;
    }

    @GetMapping
    public List<Store> getAll() {
        return storeRepository.findAll();
    }

    @GetMapping("/mine")
    public Store mine() {
        Long storeId = currentUser.get().getStoreId();
        if (storeId == null) {
            return null;
        }
        return storeRepository.findById(storeId).orElse(null);
    }

    @GetMapping("/{id}")
    public Store getById(@PathVariable Long id) {
        return storeRepository.findById(id).orElseThrow(() -> new RuntimeException("Store not found"));
    }

    @PutMapping("/{id}")
    public Store update(@PathVariable Long id, @RequestBody Store data) {
        Store store = storeRepository.findById(id).orElseThrow(() -> new RuntimeException("Store not found"));
        store.setBrand(data.getBrand());
        store.setDescription(data.getDescription());
        store.setStoreType(data.getStoreType());
        store.setAddress(data.getAddress());
        store.setPhone(data.getPhone());
        store.setEmail(data.getEmail());
        return storeRepository.save(store);
    }

    @PutMapping("/{id}/status")
    public Store changeStatus(@PathVariable Long id, @RequestParam StoreStatus status) {
        Store store = storeRepository.findById(id).orElseThrow(() -> new RuntimeException("Store not found"));
        store.setStatus(status);
        return storeRepository.save(store);
    }
}
