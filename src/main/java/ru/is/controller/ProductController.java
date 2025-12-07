package ru.is.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import ru.is.model.Product;
import ru.is.service.ProductService;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    private void notifyClients(String type, Product product) {
        try {
            if (messagingTemplate != null) {
                Map<String, Object> message = new HashMap<>();
                message.put("type", type);
                message.put("product", product);
                messagingTemplate.convertAndSend("/topic/products", message);
            }
        } catch (Exception e) {
            System.err.println("WebSocket notification failed: " + e.getMessage());
        }
    }

    @PostMapping(produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> create(@Valid @RequestBody Product product) {
        try {
            Product created = productService.create(product);
            notifyClients("CREATE", created);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return productService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size,
            @RequestParam(value = "sortField", required = false) String sortField,
            @RequestParam(value = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(value = "filter", required = false) String filter) {
        try {
            Map<String, Object> result = productService.findAll(page, size, sortField, sortOrder, filter);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Return empty result instead of error if database is empty or table doesn't exist
            System.err.println("Error in getAll products: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("content", java.util.Collections.emptyList());
            emptyResult.put("totalElements", 0);
            emptyResult.put("totalPages", 0);
            emptyResult.put("currentPage", page);
            emptyResult.put("size", size);
            return ResponseEntity.ok(emptyResult);
        }
    }

    @PutMapping(value = "/{id}", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody Product product) {
        try {
            Product updated = productService.update(id, product);
            notifyClients("UPDATE", updated);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            Product product = productService.findById(id).orElse(null);
            productService.delete(id);
            if (product != null) {
                notifyClients("DELETE", product);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Special operations
    @GetMapping("/special/average-rating")
    public ResponseEntity<?> getAverageRating() {
        try {
            double average = productService.calculateAverageRating();
            Map<String, Object> result = new HashMap<>();
            result.put("averageRating", average);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/special/max-name")
    public ResponseEntity<?> getMaxName() {
        try {
            Product product = productService.findMaxName();
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/special/unique-part-numbers")
    public ResponseEntity<?> getUniquePartNumbers() {
        try {
            List<String> partNumbers = productService.findUniquePartNumbers();
            Map<String, Object> result = new HashMap<>();
            result.put("partNumbers", partNumbers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/special/by-manufacturer/{manufacturerId}")
    public ResponseEntity<?> getByManufacturer(@PathVariable int manufacturerId) {
        try {
            List<Product> products = productService.findByManufacturer(manufacturerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/special/by-price-range")
    public ResponseEntity<?> getByPriceRange(
            @RequestParam("minPrice") double minPrice,
            @RequestParam("maxPrice") double maxPrice) {
        try {
            List<Product> products = productService.findByPriceRange(minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

