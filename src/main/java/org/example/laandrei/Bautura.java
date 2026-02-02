package org.example.laandrei;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Entitate pentru produsele de tip Bautura.
 * Moștenește din Produs și folosește SINGLE_TABLE inheritance.
 */
@Entity
@DiscriminatorValue("BAUTURA")
public class Bautura extends Produs {

    @Column(name = "volum")
    private Integer volum;

    public Bautura() {
        super();
    }

    public Bautura(String nume, double pret, String categorie, Integer volum) {
        super(nume, pret, categorie, volum + "ml");
        this.volum = volum;
    }

    public Integer getVolum() {
        return volum;
    }

    public void setVolum(Integer volum) {
        this.volum = volum;
        setGramajVolum(volum + "ml");
    }
}

