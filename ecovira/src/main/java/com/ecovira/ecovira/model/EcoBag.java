package com.ecovira.ecovira.model;

import jakarta.persistence.*;

@Entity
@Table(name = "eco_bags")
public class EcoBag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    protected EcoBag() {
    }
}