package org.example.laandrei.service;

import org.example.laandrei.model.*;
import org.example.laandrei.repository.ComandaRepository;
import org.example.laandrei.repository.MasaRepository;

import java.util.List;

/**
 * Service pentru gestionarea comenzilor.
 * SEPARARE MVC: Logică de business pentru comenzi.
 */
public class ComandaService {

    private final ComandaRepository comandaRepository;
    private final MasaRepository masaRepository;
    private final OfertaService ofertaService;

    public ComandaService(ComandaRepository comandaRepository,
                         MasaRepository masaRepository,
                         OfertaService ofertaService) {
        this.comandaRepository = comandaRepository;
        this.masaRepository = masaRepository;
        this.ofertaService = ofertaService;
    }

    /**
     * Crează o comandă nouă pentru o masă și un ospătar.
     */
    public Comanda createComanda(User user, Masa masa) {
        // Actualizează statusul mesei
        masa.setStatus(StatusMasa.OCUPATA);
        masaRepository.save(masa);

        return new Comanda(user, masa);
    }

    /**
     * Adaugă un produs în comandă.
     */
    public void adaugaProdus(Comanda comanda, org.example.laandrei.Produs produs, int cantitate) {
        // Verifică dacă produsul există deja în comandă
        ComandaItem existingItem = comanda.getItems().stream()
                .filter(item -> item.getProdus().getId().equals(produs.getId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // Crește cantitatea
            existingItem.setCantitate(existingItem.getCantitate() + cantitate);
        } else {
            // Adaugă item nou
            ComandaItem newItem = new ComandaItem(produs, cantitate);
            comanda.addItem(newItem);
        }

        // Aplică oferte și recalculează totaluri
        recalculeazaComanda(comanda);
    }

    /**
     * Șterge un item din comandă.
     */
    public void stergeItem(Comanda comanda, ComandaItem item) {
        comanda.removeItem(item);
        recalculeazaComanda(comanda);
    }

    /**
     * Actualizează cantitatea unui item.
     */
    public void actualizeazaCantitate(Comanda comanda, ComandaItem item, int cantitateNoua) {
        if (cantitateNoua <= 0) {
            stergeItem(comanda, item);
        } else {
            item.setCantitate(cantitateNoua);
            recalculeazaComanda(comanda);
        }
    }

    /**
     * Recalculează totaluri și aplică oferte.
     */
    public void recalculeazaComanda(Comanda comanda) {
        // Aplică oferte
        ofertaService.aplicaOferte(comanda.getItems());

        // Recalculează totaluri
        comanda.recalculeazaTotaluri();
    }

    /**
     * Finalizează comanda și eliberează masa.
     */
    public void finalizeazaComanda(Comanda comanda) {
        comanda.setStatus(StatusComanda.PLATITA);

        // Salvează comanda în DB
        comandaRepository.save(comanda);

        // Eliberează masa
        Masa masa = comanda.getMasa();
        masa.setStatus(StatusMasa.LIBERA);
        masaRepository.save(masa);
    }

    /**
     * Anulează comanda și eliberează masa.
     */
    public void anuleazaComanda(Comanda comanda) {
        comanda.setStatus(StatusComanda.ANULATA);

        // Eliberează masa
        Masa masa = comanda.getMasa();
        masa.setStatus(StatusMasa.LIBERA);
        masaRepository.save(masa);
    }

    /**
     * Returnează istoricul comenzilor pentru un utilizator.
     */
    public List<Comanda> getIstoricByUser(User user) {
        return comandaRepository.findByUser(user);
    }

    /**
     * Returnează istoricul global al tuturor comenzilor.
     */
    public List<Comanda> getIstoricGlobal() {
        return comandaRepository.findAll();
    }

    /**
     * Calculează încasările totale pentru un utilizator.
     */
    public double getIncasariByUser(User user) {
        return comandaRepository.getTotalIncasariByUser(user);
    }

    /**
     * Calculează încasările totale ale restaurantului.
     */
    public double getIncasariTotale() {
        return comandaRepository.getTotalIncasari();
    }
}

