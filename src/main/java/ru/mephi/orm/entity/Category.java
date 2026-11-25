package ru.mephi.orm.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

}

