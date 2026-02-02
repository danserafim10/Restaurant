package org.example.laandrei.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitate pentru comenzile plasate în restaurant.
 */
@Entity
@Table(name = "comenzi")
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relație Many-to-One cu User (ospătarul care a procesat comanda)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Relație Many-to-One cu Masa
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "masa_id", nullable = false)
    private Masa masa;

    @Column(name = "data_comanda", nullable = false)
    private LocalDateTime dataComanda;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusComanda status;

    @Column(name = "subtotal", nullable = false)
    private double subtotal;

    @Column(name = "total_reduceri", nullable = false)
    private double totalReduceri;

    @Column(name = "total", nullable = false)
    private double total;

    @Column(name = "observatii", length = 500)
    private String observatii;

    // Relație One-to-Many cu produsele din comandă
    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComandaItem> items = new ArrayList<>();

    public Comanda() {
        this.dataComanda = LocalDateTime.now();
        this.status = StatusComanda.IN_ASTEPTARE;
        this.subtotal = 0.0;
        this.totalReduceri = 0.0;
        this.total = 0.0;
    }

    public Comanda(User user, Masa masa) {
        this();
        this.user = user;
        this.masa = masa;
    }

    /**
     * Adaugă un item în comandă și recalculează totalurile.
     */
    public void addItem(ComandaItem item) {
        items.add(item);
        item.setComanda(this);
        recalculeazaTotaluri();
    }

    /**
     * Șterge un item din comandă și recalculează totalurile.
     */
    public void removeItem(ComandaItem item) {
        items.remove(item);
        item.setComanda(null);
        recalculeazaTotaluri();
    }

    /**
     * Recalculează subtotal, reduceri și total.
     */
    public void recalculeazaTotaluri() {
        this.subtotal = items.stream()
                .mapToDouble(item -> item.getPretUnitar() * item.getCantitate())
                .sum();

        this.totalReduceri = items.stream()
                .mapToDouble(ComandaItem::getReducere)
                .sum();

        this.total = subtotal - totalReduceri;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Masa getMasa() {
        return masa;
    }

    public void setMasa(Masa masa) {
        this.masa = masa;
    }

    public LocalDateTime getDataComanda() {
        return dataComanda;
    }

    public void setDataComanda(LocalDateTime dataComanda) {
        this.dataComanda = dataComanda;
    }

    public StatusComanda getStatus() {
        return status;
    }

    public void setStatus(StatusComanda status) {
        this.status = status;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getTotalReduceri() {
        return totalReduceri;
    }

    public void setTotalReduceri(double totalReduceri) {
        this.totalReduceri = totalReduceri;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }

    public List<ComandaItem> getItems() {
        return items;
    }

    public void setItems(List<ComandaItem> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return "Comanda #" + id + " - Masa " + masa.getNumarMasa() + " - " + total + " RON";
    }
}

