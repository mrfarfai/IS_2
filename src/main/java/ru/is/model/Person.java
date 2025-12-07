package ru.is.model;

import ru.is.model.enums.Color;
import ru.is.model.enums.Country;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class Person {
    
    @NotBlank(message = "Person name cannot be null or empty")
    @NotNull(message = "Person name cannot be null")
    private String name;
    
    @NotNull(message = "Eye color cannot be null")
    @Enumerated(EnumType.STRING)
    private Color eyeColor;
    
    @NotNull(message = "Hair color cannot be null")
    @Enumerated(EnumType.STRING)
    private Color hairColor;
    
    @Embedded
    @Valid
    private Location location;
    
    @DecimalMin(value = "0", inclusive = false, message = "Weight must be greater than 0")
    private double weight;
    
    @NotNull(message = "Nationality cannot be null")
    @Enumerated(EnumType.STRING)
    private Country nationality;

    public Person() {
    }

    public Person(String name, Color eyeColor, Color hairColor, Country nationality) {
        this.name = name;
        this.eyeColor = eyeColor;
        this.hairColor = hairColor;
        this.nationality = nationality;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getEyeColor() {
        return eyeColor;
    }

    public void setEyeColor(Color eyeColor) {
        this.eyeColor = eyeColor;
    }

    public Color getHairColor() {
        return hairColor;
    }

    public void setHairColor(Color hairColor) {
        this.hairColor = hairColor;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public Country getNationality() {
        return nationality;
    }

    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }
}

