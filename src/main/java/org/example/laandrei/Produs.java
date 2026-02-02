package org.example.laandrei;

import javafx.beans.property.*;
import jakarta.persistence.*;

/**
 * JavaFX Bean pentru un produs din meniul restaurantului.
 * Folosește Properties pentru binding și reactivitate.
 * Entitate JPA cu mapare SINGLE_TABLE pentru ierarhie.
 */
@Entity
@Table(name = "produse")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tip_produs", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("PRODUS")
public class Produs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    private final StringProperty nume;
    @Transient
    private final DoubleProperty pret;
    @Transient
    private final StringProperty categorie;
    @Transient
    private final StringProperty gramajVolum;

    @Column(name = "nume")
    private String numeValue;
    @Column(name = "pret")
    private double pretValue;
    @Column(name = "categorie")
    private String categorieValue;
    @Column(name = "gramaj_volum")
    private String gramajVolumValue;

    public Produs() {
        this.nume = new SimpleStringProperty();
        this.pret = new SimpleDoubleProperty();
        this.categorie = new SimpleStringProperty();
        this.gramajVolum = new SimpleStringProperty();
    }

    public Produs(String nume, double pret, String categorie, String gramajVolum) {
        this();
        setNume(nume);
        setPret(pret);
        setCategorie(categorie);
        setGramajVolum(gramajVolum);
    }

    // Property getters (pentru binding)
    public StringProperty numeProperty() {
        return nume;
    }

    public DoubleProperty pretProperty() {
        return pret;
    }

    public StringProperty categorieProperty() {
        return categorie;
    }

    public StringProperty gramajVolumProperty() {
        return gramajVolum;
    }

    // Getteri standard
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNume() {
        return numeValue;
    }

    public double getPret() {
        return pretValue;
    }

    public String getCategorie() {
        return categorieValue;
    }

    public String getGramajVolum() {
        return gramajVolumValue;
    }

    // Setteri standard
    public void setNume(String nume) {
        this.numeValue = nume;
        this.nume.set(nume);
    }

    public void setPret(double pret) {
        this.pretValue = pret;
        this.pret.set(pret);
    }

    public void setCategorie(String categorie) {
        this.categorieValue = categorie;
        this.categorie.set(categorie);
    }

    public void setGramajVolum(String gramajVolum) {
        this.gramajVolumValue = gramajVolum;
        this.gramajVolum.set(gramajVolum);
    }

    // Metoda pentru sincronizare după încărcarea din DB
    @PostLoad
    @PostUpdate
    public void syncProperties() {
        this.nume.set(numeValue);
        this.pret.set(pretValue);
        this.categorie.set(categorieValue);
        this.gramajVolum.set(gramajVolumValue);
    }

    // Metoda pentru sincronizare înainte de salvare în DB
    @PrePersist
    @PreUpdate
    public void syncValues() {
        this.numeValue = this.nume.get();
        this.pretValue = this.pret.get();
        this.categorieValue = this.categorie.get();
        this.gramajVolumValue = this.gramajVolum.get();
    }

    @Override
    public String toString() {
        return nume.get();
    }
}

