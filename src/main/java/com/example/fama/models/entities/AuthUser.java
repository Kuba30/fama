package com.example.fama.models.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "users", schema = "auth") // ← points to auth schema
public class AuthUser {

    @Id
    private Long id;

    @Column(name = "email")
    private String email;

    @Column(name = "name")
    private String name;
}
