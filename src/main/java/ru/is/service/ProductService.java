package ru.is.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.is.model.Product;
import ru.is.model.Organization;
import ru.is.repository.ProductRepository;
import ru.is.repository.OrganizationRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductService {
    
    private final ProductRepository productRepository;
    private final OrganizationRepository organizationRepository;

    @Autowired
    public ProductService(ProductRepository productRepository, OrganizationRepository organizationRepository) {
        this.productRepository = productRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public Product create(Product product) {
        try {
            // Validate manufacturer
            if (product.getManufacturer() == null || product.getManufacturer().getId() == 0) {
                throw new IllegalArgumentException("Manufacturer is required");
            }
            
            // Ensure manufacturer exists
            Organization manufacturer = organizationRepository.findById(product.getManufacturer().getId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found with id: " + product.getManufacturer().getId()));
            product.setManufacturer(manufacturer);
            
            return productRepository.save(product);
        } catch (Exception e) {
            System.err.println("Error creating product: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Map<String, Object> findAll(int page, int size, String sortField, String sortOrder, String filter) {
        try {
            // Validate parameters
            if (size <= 0) {
                size = 10; // Default page size
            }
            if (page < 0) {
                page = 0;
            }
            
            List<Product> products = productRepository.findAll(page, size, sortField, sortOrder, filter);
            long total = productRepository.count(filter);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", products != null ? products : java.util.Collections.emptyList());
            result.put("totalElements", total);
            result.put("totalPages", size > 0 ? (int) Math.ceil((double) total / size) : 0);
            result.put("currentPage", page);
            result.put("size", size);
            return result;
        } catch (Exception e) {
            System.err.println("Error in ProductService.findAll: " + e.getMessage());
            e.printStackTrace();
            // Return empty result instead of throwing exception
            Map<String, Object> result = new HashMap<>();
            result.put("content", java.util.Collections.emptyList());
            result.put("totalElements", 0);
            result.put("totalPages", 0);
            result.put("currentPage", page);
            result.put("size", size);
            return result;
        }
    }

    @Transactional
    public Product update(Long id, Product product) {
        Optional<Product> existing = productRepository.findById(id);
        if (existing.isPresent()) {
            Product existingProduct = existing.get();
            existingProduct.setName(product.getName());
            existingProduct.setCoordinates(product.getCoordinates());
            existingProduct.setUnitOfMeasure(product.getUnitOfMeasure());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setManufactureCost(product.getManufactureCost());
            existingProduct.setRating(product.getRating());
            existingProduct.setPartNumber(product.getPartNumber());
            existingProduct.setOwner(product.getOwner());
            
            // Handle manufacturer
            if (product.getManufacturer() != null && product.getManufacturer().getId() != 0) {
                Organization manufacturer = organizationRepository.findById(product.getManufacturer().getId())
                    .orElseThrow(() -> new RuntimeException("Manufacturer not found with id: " + product.getManufacturer().getId()));
                existingProduct.setManufacturer(manufacturer);
            } else {
                throw new RuntimeException("Manufacturer is required");
            }
            
            return productRepository.save(existingProduct);
        }
        throw new RuntimeException("Product not found with id: " + id);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        // Cascade delete: if manufacturer is deleted, products are also deleted
        // This is handled by database constraints or we can manually delete related products
        productRepository.delete(product);
    }

    // Special operations
    public double calculateAverageRating() {
        return productRepository.calculateAverageRating();
    }

    public Product findMaxName() {
        return productRepository.findMaxName();
    }

    public List<String> findUniquePartNumbers() {
        return productRepository.findUniquePartNumbers();
    }

    public List<Product> findByManufacturer(int manufacturerId) {
        return productRepository.findByManufacturer(manufacturerId);
    }

    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        return productRepository.findByPriceRange(minPrice, maxPrice);
    }
}

