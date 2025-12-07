package ru.is.model;

import ru.is.model.enums.OrganizationType;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "organizations")
public class Organization {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "organization_seq")
    @SequenceGenerator(name = "organization_seq", sequenceName = "organization_id_seq", allocationSize = 1)
    private int id;
    
    @NotBlank(message = "Organization name cannot be null or empty")
    @NotNull(message = "Organization name cannot be null")
    @Column(nullable = false)
    private String name;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "official_street")),
        @AttributeOverride(name = "town.x", column = @Column(name = "official_town_x")),
        @AttributeOverride(name = "town.y", column = @Column(name = "official_town_y")),
        @AttributeOverride(name = "town.name", column = @Column(name = "official_town_name"))
    })
    @Valid
    private Address officialAddress;
    
    @NotNull(message = "Annual turnover cannot be null")
    @Min(value = 1, message = "Annual turnover must be greater than 0")
    @Column(nullable = false)
    private Integer annualTurnover;
    
    @Min(value = 1, message = "Employees count must be greater than 0")
    @Column(nullable = false)
    private int employeesCount;
    
    @DecimalMin(value = "0", inclusive = false, message = "Rating must be greater than 0")
    @Column(nullable = false)
    private float rating;
    
    @Enumerated(EnumType.STRING)
    private OrganizationType type;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "postal_street")),
        @AttributeOverride(name = "town.x", column = @Column(name = "postal_town_x")),
        @AttributeOverride(name = "town.y", column = @Column(name = "postal_town_y")),
        @AttributeOverride(name = "town.name", column = @Column(name = "postal_town_name"))
    })
    @NotNull(message = "Postal address cannot be null")
    @Valid
    private Address postalAddress;

    public Organization() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getOfficialAddress() {
        return officialAddress;
    }

    public void setOfficialAddress(Address officialAddress) {
        this.officialAddress = officialAddress;
    }

    public Integer getAnnualTurnover() {
        return annualTurnover;
    }

    public void setAnnualTurnover(Integer annualTurnover) {
        this.annualTurnover = annualTurnover;
    }

    public int getEmployeesCount() {
        return employeesCount;
    }

    public void setEmployeesCount(int employeesCount) {
        this.employeesCount = employeesCount;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public OrganizationType getType() {
        return type;
    }

    public void setType(OrganizationType type) {
        this.type = type;
    }

    public Address getPostalAddress() {
        return postalAddress;
    }

    public void setPostalAddress(Address postalAddress) {
        this.postalAddress = postalAddress;
    }
}

