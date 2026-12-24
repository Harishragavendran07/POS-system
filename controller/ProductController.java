package com.pos.controller;

import com.pos.config.CurrentUser;
import com.pos.model.Product;
import com.pos.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final CurrentUser currentUser;

    @PostMapping
    public Product create(@RequestBody Product product) {
        product.setId(null);
        product.setStoreId(currentUser.get().getStoreId());
        product.setCreatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    @GetMapping("/store/{storeId}")
    public List<Product> getByStore(@PathVariable Long storeId) {
        return productRepository.findByStoreId(storeId);
    }

    @GetMapping("/store/{storeId}/search")
    public List<Product> search(@PathVariable Long storeId, @RequestParam String q) {
        return productRepository.search(storeId, q);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product data) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(data.getName());
        product.setSku(data.getSku());
        product.setDescription(data.getDescription());
        product.setMrp(data.getMrp());
        product.setSellingPrice(data.getSellingPrice());
        product.setBrand(data.getBrand());
        product.setImage(data.getImage());
        product.setCategoryId(data.getCategoryId());
        return productRepository.save(product);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        productRepository.deleteById(id);
        return Map.of("message", "Product deleted");
    }
}
