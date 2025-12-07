package ru.is.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class Location {
    
    @NotNull(message = "X cannot be null")
    private Integer x;
    
    @NotNull(message = "Y cannot be null")
    private Long y;
    
    @NotNull(message = "Location name cannot be null")
    @Size(max = 832, message = "Location name length must not exceed 832 characters")
    private String name;

    public Location() {
    }

    public Location(Integer x, Long y, String name) {
        this.x = x;
        this.y = y;
        this.name = name;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public Long getY() {
        return y;
    }

    public void setY(Long y) {
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

