package org.example.laandrei.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitate pentru mesele restaurantului.
 */
@Entity
@Table(name = "mese")
public class Masa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numar_masa", unique = true, nullable = false)
    private Integer numarMasa;

    @Column(name = "capacitate", nullable = false)
    private Integer capacitate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusMasa status;

    // Relație One-to-Many cu comenzile plasate la această masă
    @OneToMany(mappedBy = "masa", cascade = CascadeType.ALL)
    private List<Comanda> comenzi = new ArrayList<>();

    public Masa() {
        this.status = StatusMasa.LIBERA;
    }

    public Masa(Integer numarMasa, Integer capacitate) {
        this();
        this.numarMasa = numarMasa;
        this.capacitate = capacitate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumarMasa() {
        return numarMasa;
    }

    public void setNumarMasa(Integer numarMasa) {
        this.numarMasa = numarMasa;
    }

    public Integer getCapacitate() {
        return capacitate;
    }

    public void setCapacitate(Integer capacitate) {
        this.capacitate = capacitate;
    }

    public StatusMasa getStatus() {
        return status;
    }

    public void setStatus(StatusMasa status) {
        this.status = status;
    }

    public List<Comanda> getComenzi() {
        return comenzi;
    }

    public void setComenzi(List<Comanda> comenzi) {
        this.comenzi = comenzi;
    }

    @Override
    public String toString() {
        return "Masa " + numarMasa + " (" + capacitate + " pers.)";
    }
}

