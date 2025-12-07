package ru.is.model;

import ru.is.model.enums.UnitOfMeasure;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
    @SequenceGenerator(name = "product_seq", sequenceName = "product_id_seq", allocationSize = 1)
    private Long id;
    
    @NotBlank(message = "Name cannot be null or empty")
    @NotNull(message = "Name cannot be null")
    @Column(nullable = false)
    private String name;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "x", column = @Column(name = "coordinates_x")),
        @AttributeOverride(name = "y", column = @Column(name = "coordinates_y"))
    })
    @NotNull(message = "Coordinates cannot be null")
    @Valid
    private Coordinates coordinates;
    
    @Column(name = "creation_date", nullable = false, updatable = false)
    // Creation date is generated automatically in @PrePersist, no validation needed
    private LocalDate creationDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "unit_of_measure", nullable = false)
    @NotNull(message = "Unit of measure cannot be null")
    private UnitOfMeasure unitOfMeasure;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    @NotNull(message = "Manufacturer cannot be null")
    // @Valid removed - manufacturer is loaded by ID in service, validation happens at DB level
    private Organization manufacturer;
    
    @DecimalMin(value = "0", inclusive = false, message = "Price must be greater than 0")
    @Column(nullable = false)
    private double price;
    
    @Column(name = "manufacture_cost")
    private int manufactureCost;
    
    @DecimalMin(value = "0", inclusive = false, message = "Rating must be greater than 0")
    @Column(nullable = false)
    private double rating;
    
    @Column(name = "part_number")
    private String partNumber;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "name", column = @Column(name = "owner_name")),
        @AttributeOverride(name = "eyeColor", column = @Column(name = "owner_eye_color")),
        @AttributeOverride(name = "hairColor", column = @Column(name = "owner_hair_color")),
        @AttributeOverride(name = "weight", column = @Column(name = "owner_weight")),
        @AttributeOverride(name = "nationality", column = @Column(name = "owner_nationality")),
        @AttributeOverride(name = "location.x", column = @Column(name = "owner_location_x")),
        @AttributeOverride(name = "location.y", column = @Column(name = "owner_location_y")),
        @AttributeOverride(name = "location.name", column = @Column(name = "owner_location_name"))
    })
    @Valid
    private Person owner;

    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = LocalDate.now();
        }
    }

    public Product() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public UnitOfMeasure getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public Organization getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(Organization manufacturer) {
        this.manufacturer = manufacturer;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getManufactureCost() {
        return manufactureCost;
    }

    public void setManufactureCost(int manufactureCost) {
        this.manufactureCost = manufactureCost;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getPartNumber() {
        return partNumber;
    }

    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person owner) {
        this.owner = owner;
    }
}

