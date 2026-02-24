package com.parts.management.model;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    private String name;

    // Constructor افتراضي مطلوب من JPA
    public Customer() {
    }

    // Constructor مع الـname
    public Customer(String name) {
        this.name = name;
    }

    // Getter
    public String getName() {
        return name;
    }

    // Setter
    public void setName(String name) {
        this.name = name;
    }

}