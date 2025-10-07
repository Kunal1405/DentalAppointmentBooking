package com.example.DentistBookingSecurity.entity;


import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "roles")
@Data
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name; // ROLE_ADMIN / ROLE_USER

    public Role() {}
    public Role(String name) { this.name = name; }

}

