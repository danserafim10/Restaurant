package org.example.laandrei.model;

import jakarta.persistence.*;
import org.example.laandrei.Produs;

/**
 * Entitate pentru un item (produs) dintr-o comandă.
 * Reprezintă o linie pe bon.
 */
@Entity
@Table(name = "comanda_items")
public class ComandaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relație Many-to-One cu Comanda
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comanda_id", nullable = false)
    private Comanda comanda;

    // Relație Many-to-One cu Produs
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produs_id", nullable = false)
    private Produs produs;

    @Column(name = "cantitate", nullable = false)
    private int cantitate;

    @Column(name = "pret_unitar", nullable = false)
    private double pretUnitar;

    @Column(name = "reducere", nullable = false)
    private double reducere;

    @Column(name = "descriere_reducere", length = 200)
    private String descriereReducere;

    public ComandaItem() {
        this.cantitate = 1;
        this.reducere = 0.0;
    }

    public ComandaItem(Produs produs, int cantitate) {
        this();
        this.produs = produs;
        this.cantitate = cantitate;
        this.pretUnitar = produs.getPret();
    }

    /**
     * Returnează prețul total pentru acest item (preț x cantitate - reducere).
     */
    public double getPretTotal() {
        return (pretUnitar * cantitate) - reducere;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Comanda getComanda() {
        return comanda;
    }

    public void setComanda(Comanda comanda) {
        this.comanda = comanda;
    }

    public Produs getProdus() {
        return produs;
    }

    public void setProdus(Produs produs) {
        this.produs = produs;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    public double getPretUnitar() {
        return pretUnitar;
    }

    public void setPretUnitar(double pretUnitar) {
        this.pretUnitar = pretUnitar;
    }

    public double getReducere() {
        return reducere;
    }

    public void setReducere(double reducere) {
        this.reducere = reducere;
    }

    public String getDescriereReducere() {
        return descriereReducere;
    }

    public void setDescriereReducere(String descriereReducere) {
        this.descriereReducere = descriereReducere;
    }

    @Override
    public String toString() {
        return cantitate + "x " + produs.getNume() + " - " + getPretTotal() + " RON";
    }
}

