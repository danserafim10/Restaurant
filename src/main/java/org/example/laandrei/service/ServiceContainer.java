package org.example.laandrei.service;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.laandrei.ProdusRepository;
import org.example.laandrei.repository.*;

/**
 * Container pentru toate serviciile aplicației.
 * Gestionează inițializarea și dependențele între servicii.
 * Implementează pattern-ul Singleton pentru acces global.
 */
public class ServiceContainer {

    private static ServiceContainer instance;

    // Entity Manager Factory (singleton)
    private final EntityManagerFactory emf;

    // Repositories
    private final UserRepository userRepository;
    private final MasaRepository masaRepository;
    private final ComandaRepository comandaRepository;
    private final OfertaRepository ofertaRepository;
    private final ProdusRepository produsRepository;

    // Services
    private final AuthService authService;
    private final OfertaService ofertaService;
    private final ComandaService comandaService;
    private final DataInitService dataInitService;
    private final ProdusFilterService produsFilterService;

    private ServiceContainer() {
        // Inițializare EntityManagerFactory
        this.emf = Persistence.createEntityManagerFactory("LaAndreiPU");

        // Inițializare Repositories
        this.userRepository = new UserRepository(emf);
        this.masaRepository = new MasaRepository(emf);
        this.comandaRepository = new ComandaRepository(emf);
        this.ofertaRepository = new OfertaRepository(emf);
        this.produsRepository = new ProdusRepository(); // Are propriul EMF

        // Inițializare Services
        this.authService = new AuthService(userRepository);
        this.ofertaService = new OfertaService(ofertaRepository);
        this.comandaService = new ComandaService(comandaRepository, masaRepository, ofertaService);
        this.dataInitService = new DataInitService(userRepository, masaRepository, ofertaRepository, produsRepository);
        this.produsFilterService = new ProdusFilterService();

        // Inițializare date default
        dataInitService.initializeData();
    }

    /**
     * Returnează instanța singleton a container-ului.
     */
    public static synchronized ServiceContainer getInstance() {
        if (instance == null) {
            instance = new ServiceContainer();
        }
        return instance;
    }

    /**
     * Închide EntityManagerFactory la oprirea aplicației.
     */
    public void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        if (produsRepository != null) {
            produsRepository.close();
        }
    }

    // Getters pentru servicii și repositories

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public MasaRepository getMasaRepository() {
        return masaRepository;
    }

    public ComandaRepository getComandaRepository() {
        return comandaRepository;
    }

    public OfertaRepository getOfertaRepository() {
        return ofertaRepository;
    }

    public ProdusRepository getProdusRepository() {
        return produsRepository;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public OfertaService getOfertaService() {
        return ofertaService;
    }

    public ComandaService getComandaService() {
        return comandaService;
    }

    public DataInitService getDataInitService() {
        return dataInitService;
    }

    public ProdusFilterService getProdusFilterService() {
        return produsFilterService;
    }

    public EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }
}

