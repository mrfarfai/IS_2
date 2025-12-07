package ru.is.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.is.model.Organization;
import ru.is.model.Product;
import ru.is.repository.OrganizationRepository;
import ru.is.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
public class OrganizationService {
    
    private final OrganizationRepository organizationRepository;
    private final ProductRepository productRepository;

    @Autowired
    public OrganizationService(OrganizationRepository organizationRepository, ProductRepository productRepository) {
        this.organizationRepository = organizationRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Organization create(Organization organization) {
        try {
            // Валидация обязательных полей перед сохранением
            if (organization.getPostalAddress() == null) {
                throw new IllegalArgumentException("Postal address is required");
            }
            if (organization.getPostalAddress().getTown() == null) {
                throw new IllegalArgumentException("Postal address town is required");
            }
            
            return organizationRepository.save(organization);
        } catch (Exception e) {
            System.err.println("Error creating organization: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<Organization> findById(int id) {
        return organizationRepository.findById(id);
    }

    public List<Organization> findAll() {
        return organizationRepository.findAll();
    }

    @Transactional
    public Organization update(int id, Organization organization) {
        Optional<Organization> existing = organizationRepository.findById(id);
        if (existing.isPresent()) {
            Organization existingOrg = existing.get();
            existingOrg.setName(organization.getName());
            existingOrg.setOfficialAddress(organization.getOfficialAddress());
            existingOrg.setAnnualTurnover(organization.getAnnualTurnover());
            existingOrg.setEmployeesCount(organization.getEmployeesCount());
            existingOrg.setRating(organization.getRating());
            existingOrg.setType(organization.getType());
            existingOrg.setPostalAddress(organization.getPostalAddress());
            return organizationRepository.save(existingOrg);
        }
        throw new RuntimeException("Organization not found with id: " + id);
    }

    @Transactional
    public void delete(int id) {
        Organization organization = organizationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Organization not found with id: " + id));
        
        // Cascade delete: delete all products with this manufacturer
        List<Product> products = productRepository.findByManufacturer(id);
        for (Product product : products) {
            productRepository.delete(product);
        }
        
        organizationRepository.delete(organization);
    }
}

