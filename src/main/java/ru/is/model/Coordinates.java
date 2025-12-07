package ru.is.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class Coordinates {
    
    @NotNull(message = "X coordinate cannot be null")
    private Integer x;
    
    @DecimalMin(value = "-30", inclusive = false, message = "Y coordinate must be greater than -30")
    private double y;

    public Coordinates() {
    }

    public Coordinates(Integer x, double y) {
        this.x = x;
        this.y = y;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }
}

