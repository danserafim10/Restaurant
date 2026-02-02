package org.example.laandrei;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

/**
 * Repository pentru gestionarea produselor în baza de date.
 * Gestionează tranzacțiile și operațiile CRUD.
 */
public class ProdusRepository {
    private static final String PERSISTENCE_UNIT_NAME = "LaAndreiPU";
    private EntityManagerFactory emf;

    public ProdusRepository() {
        try {
            this.emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        } catch (Exception e) {
            System.err.println("Eroare la inițializarea EntityManagerFactory: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Nu s-a putut conecta la baza de date. Verificați PostgreSQL.", e);
        }
    }

    /**
     * Returnează toate produsele din baza de date.
     */
    public List<Produs> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Produs p", Produs.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Salvează un produs în baza de date.
     */
    public void save(Produs produs) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (produs.getId() == null) {
                em.persist(produs);
            } else {
                em.merge(produs);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Salvează o listă de produse în baza de date.
     */
    public void saveAll(List<Produs> produse) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            for (Produs produs : produse) {
                if (produs.getId() == null) {
                    em.persist(produs);
                } else {
                    em.merge(produs);
                }
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Șterge un produs din baza de date.
     */
    public void delete(Produs produs) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Produs managed = em.find(Produs.class, produs.getId());
            if (managed != null) {
                em.remove(managed);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Închide EntityManagerFactory la oprirea aplicației.
     */
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}

