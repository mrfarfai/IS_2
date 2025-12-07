package ru.is.repository;

import org.springframework.stereotype.Repository;
import ru.is.model.Organization;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class OrganizationRepository {
    
    @PersistenceContext
    private EntityManager entityManager;

    public Organization save(Organization organization) {
        try {
            if (organization.getId() == 0) {
                entityManager.persist(organization);
                entityManager.flush(); // Принудительно выполняем SQL для получения ID
                return organization;
            } else {
                Organization merged = entityManager.merge(organization);
                entityManager.flush();
                return merged;
            }
        } catch (Exception e) {
            System.err.println("Error saving organization: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<Organization> findById(int id) {
        Organization organization = entityManager.find(Organization.class, id);
        return Optional.ofNullable(organization);
    }

    public List<Organization> findAll() {
        CriteriaQuery<Organization> query = entityManager.getCriteriaBuilder().createQuery(Organization.class);
        query.select(query.from(Organization.class));
        return entityManager.createQuery(query).getResultList();
    }

    public void delete(Organization organization) {
        entityManager.remove(entityManager.contains(organization) ? organization : entityManager.merge(organization));
    }

    public void deleteById(int id) {
        Organization organization = entityManager.find(Organization.class, id);
        if (organization != null) {
            entityManager.remove(organization);
        }
    }
}

