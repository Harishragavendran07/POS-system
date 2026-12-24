package com.pos.controller;

import com.pos.config.CurrentUser;
import com.pos.model.Category;
import com.pos.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final CurrentUser currentUser;

    @PostMapping
    public Category create(@RequestBody Category category) {
        category.setId(null);
        category.setStoreId(currentUser.get().getStoreId());
        return categoryRepository.save(category);
    }

    @GetMapping("/store/{storeId}")
    public List<Category> getByStore(@PathVariable Long storeId) {
        return categoryRepository.findByStoreId(storeId);
    }

    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @RequestBody Category data) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(data.getName());
        return categoryRepository.save(category);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return Map.of("message", "Category deleted");
    }
}
