package org.example.laandrei.service;

import org.example.laandrei.ProdusRepository;
import org.example.laandrei.model.*;
import org.example.laandrei.repository.*;

/**
 * Serviciu pentru inițializarea datelor în baza de date.
 * Creează utilizatori, mese, oferte și produse default.
 */
public class DataInitService {

    private final UserRepository userRepository;
    private final MasaRepository masaRepository;
    private final OfertaRepository ofertaRepository;
    private final ProdusRepository produsRepository;

    public DataInitService(UserRepository userRepository, MasaRepository masaRepository,
            OfertaRepository ofertaRepository, ProdusRepository produsRepository) {
        this.userRepository = userRepository;
        this.masaRepository = masaRepository;
        this.ofertaRepository = ofertaRepository;
        this.produsRepository = produsRepository;
    }

    /**
     * Inițializează toate datele necesare (utilizatori, mese, oferte)
     */
    public void initializeData() {
        initializeDefaultUsers();
        initializeDefaultMese();
        initializeDefaultOferte();
        System.out.println("Initializare date completa!");
    }

    /**
     * Inițializează utilizatorii default (Manager și Ospătar)
     */
    private void initializeDefaultUsers() {
        // Manager
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", "pass123", "Andrei Manager", Role.MANAGER);
            userRepository.save(admin);
            System.out.println("Manager creat: admin / pass123");
        }

        // Ospătar
        if (userRepository.findByUsername("waiter").isEmpty()) {
            User waiter = new User("waiter", "pass123", "Ion Ospatar", Role.WAITER);
            userRepository.save(waiter);
            System.out.println("Ospatar creat: waiter / pass123");
        }
    }

    /**
     * Inițializează mesele din restaurant
     */
    private void initializeDefaultMese() {
        if (masaRepository.findAll().isEmpty()) {
            for (int i = 1; i <= 10; i++) {
                Masa masa = new Masa(i, 4);
                masaRepository.save(masa);
            }
            System.out.println("10 mese create");
        }
    }

    /**
     * Inițializează ofertele disponibile
     */
    private void initializeDefaultOferte() {
        if (ofertaRepository.findAll().isEmpty()) {
            Oferta happyHour = new Oferta("HAPPY_HOUR", "Happy Hour",
                    "La fiecare a doua bautura, pretul e redus la jumatate");
            happyHour.setActiva(true);
            ofertaRepository.save(happyHour);

            Oferta mealDeal = new Oferta("MEAL_DEAL", "Meal Deal",
                    "La Pizza, cel mai ieftin desert comandat cu 25% reducere");
            mealDeal.setActiva(true);
            ofertaRepository.save(mealDeal);

            Oferta partyPack = new Oferta("PARTY_PACK", "Party Pack",
                    "La 4 Pizza comandate, una e din partea casei (cea mai ieftina)");
            partyPack.setActiva(true);
            ofertaRepository.save(partyPack);

            System.out.println("3 oferte create");
        }
    }
}
