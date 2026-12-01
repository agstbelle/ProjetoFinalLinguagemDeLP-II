package com.ecovira.ecovira.model;


import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;


@Embeddable
public class Endereco {
    @Embedded 
    private Cep cep;
    private String bairro;
    private String rua;
    private int numero;
}
