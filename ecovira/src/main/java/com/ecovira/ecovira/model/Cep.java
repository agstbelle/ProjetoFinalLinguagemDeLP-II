package com.ecovira.ecovira.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable
public class Cep {

    @Column(name = "cep", length = 9)
    private String valor;

    protected Cep() {
    }

    public Cep(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}