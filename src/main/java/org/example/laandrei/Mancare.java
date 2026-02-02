package org.example.laandrei;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Entitate pentru produsele de tip Mancare.
 * Moștenește din Produs și folosește SINGLE_TABLE inheritance.
 */
@Entity
@DiscriminatorValue("MANCARE")
public class Mancare extends Produs {

    @Column(name = "gramaj")
    private Integer gramaj;

    public Mancare() {
        super();
    }

    public Mancare(String nume, double pret, String categorie, Integer gramaj) {
        super(nume, pret, categorie, gramaj + "g");
        this.gramaj = gramaj;
    }

    public Integer getGramaj() {
        return gramaj;
    }

    public void setGramaj(Integer gramaj) {
        this.gramaj = gramaj;
        setGramajVolum(gramaj + "g");
    }
}

