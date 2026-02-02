package org.example.laandrei.service;

import org.example.laandrei.Bautura;
import org.example.laandrei.Mancare;
import org.example.laandrei.Produs;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service pentru filtrare și căutare produse folosind Streams API.
 * CERINȚĂ: Filtrare complexă cu Streams + Optional pentru căutare.
 */
public class ProdusFilterService {

    /**
     * Filtrează produse după mai multe criterii folosind Streams API.
     *
     * @param produse Lista de produse
     * @param tipProdus "TOATE", "MANCARE", "BAUTURA"
     * @param categorie null pentru toate, sau categorie specifică
     * @param pretMin Preț minim (inclusiv)
     * @param pretMax Preț maxim (inclusiv)
     * @return Lista filtrată
     */
    public List<Produs> filtreazaProduse(List<Produs> produse,
                                         String tipProdus,
                                         String categorie,
                                         double pretMin,
                                         double pretMax) {
        return produse.stream()
                .filter(p -> filtreazaDupaTip(p, tipProdus))
                .filter(p -> filtreazaDupaCategorie(p, categorie))
                .filter(p -> filtreazaDupaPret(p, pretMin, pretMax))
                .collect(Collectors.toList());
    }

    /**
     * Filtrează după tip produs.
     */
    private boolean filtreazaDupaTip(Produs produs, String tipProdus) {
        if (tipProdus == null || tipProdus.equals("TOATE")) {
            return true;
        }

        if (tipProdus.equals("MANCARE")) {
            return produs instanceof Mancare;
        }

        if (tipProdus.equals("BAUTURA")) {
            return produs instanceof Bautura;
        }

        return true;
    }

    /**
     * Filtrează după categorie.
     */
    private boolean filtreazaDupaCategorie(Produs produs, String categorie) {
        if (categorie == null || categorie.equals("TOATE")) {
            return true;
        }

        return produs.getCategorie() != null &&
               produs.getCategorie().equalsIgnoreCase(categorie);
    }

    /**
     * Filtrează după interval de preț.
     */
    private boolean filtreazaDupaPret(Produs produs, double pretMin, double pretMax) {
        return produs.getPret() >= pretMin && produs.getPret() <= pretMax;
    }

    /**
     * Caută produs după nume folosind Optional (CERINȚĂ).
     * Returnează primul produs care conține textul căutat (case-insensitive).
     */
    public Optional<Produs> cautaDupaNume(List<Produs> produse, String numeSearchTerm) {
        if (numeSearchTerm == null || numeSearchTerm.trim().isEmpty()) {
            return Optional.empty();
        }

        String searchLower = numeSearchTerm.toLowerCase();

        return produse.stream()
                .filter(p -> p.getNume().toLowerCase().contains(searchLower))
                .findFirst();
    }

    /**
     * Caută toate produsele care conțin textul căutat (pentru listă de rezultate).
     */
    public List<Produs> cautaToateDupaNume(List<Produs> produse, String numeSearchTerm) {
        if (numeSearchTerm == null || numeSearchTerm.trim().isEmpty()) {
            return produse;
        }

        String searchLower = numeSearchTerm.toLowerCase();

        return produse.stream()
                .filter(p -> p.getNume().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
    }

    /**
     * Returnează toate categoriile unice din lista de produse.
     */
    public List<String> getCategoriiUnice(List<Produs> produse) {
        return produse.stream()
                .map(Produs::getCategorie)
                .filter(cat -> cat != null && !cat.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Filtrare vegetarian (exemple - poate fi extins).
     * Exclude produse cu carne sau ingrediente animale.
     */
    public List<Produs> filtreazaVegetarian(List<Produs> produse) {
        return produse.stream()
                .filter(p -> {
                    String nume = p.getNume().toLowerCase();
                    // Exclude produse cu carne sau ingrediente de origine animală
                    return !nume.contains("carne") &&
                           !nume.contains("pui") &&
                           !nume.contains("porc") &&
                           !nume.contains("vita") &&
                           !nume.contains("salam") &&
                           !nume.contains("bacon") &&
                           !nume.contains("peste") &&
                           !nume.contains("ton") &&
                           !nume.contains("diavola") &&  // Pizza cu salam
                           !nume.contains("carbonara");  // Paste cu bacon
                })
                .collect(Collectors.toList());
    }
}

