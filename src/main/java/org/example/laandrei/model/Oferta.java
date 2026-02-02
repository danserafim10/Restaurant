package org.example.laandrei.model;

import jakarta.persistence.*;

/**
 * Entitate pentru configurarea ofertelor active în restaurant.
 */
@Entity
@Table(name = "oferte")
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cod_oferta", unique = true, nullable = false, length = 50)
    private String codOferta;

    @Column(name = "nume_oferta", nullable = false, length = 100)
    private String numeOferta;

    @Column(name = "descriere", length = 500)
    private String descriere;

    @Column(name = "activa", nullable = false)
    private boolean activa;

    public Oferta() {
        this.activa = false;
    }

    public Oferta(String codOferta, String numeOferta, String descriere) {
        this();
        this.codOferta = codOferta;
        this.numeOferta = numeOferta;
        this.descriere = descriere;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodOferta() {
        return codOferta;
    }

    public void setCodOferta(String codOferta) {
        this.codOferta = codOferta;
    }

    public String getNumeOferta() {
        return numeOferta;
    }

    public void setNumeOferta(String numeOferta) {
        this.numeOferta = numeOferta;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return numeOferta + (activa ? " (ACTIV)" : " (INACTIV)");
    }
}

