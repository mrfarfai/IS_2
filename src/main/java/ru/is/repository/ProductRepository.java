package ru.is.repository;

import org.springframework.stereotype.Repository;
import ru.is.model.Product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {
    
    @PersistenceContext
    private EntityManager entityManager;

    public Product save(Product product) {
        try {
            if (product.getId() == null) {
                entityManager.persist(product);
                entityManager.flush(); // Принудительно выполняем SQL для получения ошибок валидации
                return product;
            } else {
                Product merged = entityManager.merge(product);
                entityManager.flush();
                return merged;
            }
        } catch (Exception e) {
            System.err.println("Error saving product: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<Product> findById(Long id) {
        Product product = entityManager.find(Product.class, id);
        return Optional.ofNullable(product);
    }

    public List<Product> findAll() {
        CriteriaQuery<Product> query = entityManager.getCriteriaBuilder().createQuery(Product.class);
        query.select(query.from(Product.class));
        return entityManager.createQuery(query).getResultList();
    }

    public List<Product> findAll(int page, int size, String sortField, String sortOrder, String filter) {
        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Product> cq = cb.createQuery(Product.class);
            Root<Product> root = cq.from(Product.class);
            
            if (filter != null && !filter.trim().isEmpty()) {
                // Filter by exact match on string fields
                Predicate namePredicate = cb.equal(cb.lower(root.get("name")), filter.toLowerCase());
                Predicate partNumberPredicate = cb.equal(cb.lower(root.get("partNumber")), filter.toLowerCase());
                cq.where(cb.or(namePredicate, partNumberPredicate));
            }
            
            if (sortField != null && !sortField.trim().isEmpty()) {
                try {
                    // Validate that the field exists
                    root.get(sortField);
                    if ("asc".equalsIgnoreCase(sortOrder)) {
                        cq.orderBy(cb.asc(root.get(sortField)));
                    } else {
                        cq.orderBy(cb.desc(root.get(sortField)));
                    }
                } catch (IllegalArgumentException e) {
                    // Invalid sort field, ignore sorting
                    System.err.println("Invalid sort field: " + sortField + ", ignoring sort");
                }
            }
            
            TypedQuery<Product> query = entityManager.createQuery(cq);
            
            // Ensure page and size are valid
            if (page < 0) page = 0;
            if (size < 1) size = 10;
            
            query.setFirstResult(page * size);
            query.setMaxResults(size);
            
            List<Product> results = query.getResultList();
            return results != null ? results : new java.util.ArrayList<>();
        } catch (jakarta.persistence.PersistenceException e) {
            // Handle case when table doesn't exist
            if (e.getMessage() != null && (e.getMessage().contains("does not exist") || e.getMessage().contains("relation") || e.getMessage().contains("table"))) {
                System.err.println("Products table may not exist yet. Returning empty list.");
                return new java.util.ArrayList<>();
            }
            System.err.println("Error in ProductRepository.findAll: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } catch (Exception e) {
            System.err.println("Error in ProductRepository.findAll: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    public long count(String filter) {
        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Long> cq = cb.createQuery(Long.class);
            Root<Product> root = cq.from(Product.class);
            cq.select(cb.count(root));
            
            if (filter != null && !filter.trim().isEmpty()) {
                Predicate namePredicate = cb.equal(cb.lower(root.get("name")), filter.toLowerCase());
                Predicate partNumberPredicate = cb.equal(cb.lower(root.get("partNumber")), filter.toLowerCase());
                cq.where(cb.or(namePredicate, partNumberPredicate));
            }
            
            Long result = entityManager.createQuery(cq).getSingleResult();
            return result != null ? result : 0L;
        } catch (Exception e) {
            System.err.println("Error in ProductRepository.count: " + e.getMessage());
            e.printStackTrace();
            // Return 0 if table doesn't exist or other error
            return 0L;
        }
    }

    public void delete(Product product) {
        entityManager.remove(entityManager.contains(product) ? product : entityManager.merge(product));
    }

    public void deleteById(Long id) {
        Product product = entityManager.find(Product.class, id);
        if (product != null) {
            entityManager.remove(product);
        }
    }

    // Special operations
    public double calculateAverageRating() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Double> cq = cb.createQuery(Double.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(cb.avg(root.get("rating")));
        Double result = entityManager.createQuery(cq).getSingleResult();
        return result != null ? result : 0.0;
    }

    public Product findMaxName() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.orderBy(cb.desc(cb.length(root.get("name"))));
        TypedQuery<Product> query = entityManager.createQuery(cq);
        query.setMaxResults(1);
        List<Product> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<String> findUniquePartNumbers() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> cq = cb.createQuery(String.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(root.get("partNumber")).distinct(true);
        cq.where(cb.isNotNull(root.get("partNumber")));
        return entityManager.createQuery(cq).getResultList();
    }

    public List<Product> findByManufacturer(int manufacturerId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.where(cb.equal(root.get("manufacturer").get("id"), manufacturerId));
        return entityManager.createQuery(cq).getResultList();
    }

    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        Predicate minPredicate = cb.greaterThanOrEqualTo(root.get("price"), minPrice);
        Predicate maxPredicate = cb.lessThanOrEqualTo(root.get("price"), maxPrice);
        cq.where(cb.and(minPredicate, maxPredicate));
        return entityManager.createQuery(cq).getResultList();
    }
}

