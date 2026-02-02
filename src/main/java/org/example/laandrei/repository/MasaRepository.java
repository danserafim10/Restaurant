package org.example.laandrei.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.example.laandrei.model.Masa;
import org.example.laandrei.model.StatusMasa;

import java.util.List;
import java.util.Optional;

/**
 * Repository pentru gestionarea meselor restaurantului.
 */
public class MasaRepository {

    private final EntityManagerFactory emf;

    public MasaRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /**
     * Returnează toate mesele.
     */
    public List<Masa> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Masa m ORDER BY m.numarMasa", Masa.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Găsește mesă după ID.
     */
    public Optional<Masa> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Masa masa = em.find(Masa.class, id);
            return Optional.ofNullable(masa);
        } finally {
            em.close();
        }
    }

    /**
     * Găsește mesă după numărul mesei.
     */
    public Optional<Masa> findByNumarMasa(Integer numarMasa) {
        EntityManager em = emf.createEntityManager();
        try {
            Masa masa = em.createQuery("SELECT m FROM Masa m WHERE m.numarMasa = :numarMasa", Masa.class)
                    .setParameter("numarMasa", numarMasa)
                    .getSingleResult();
            return Optional.of(masa);
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează mesele cu un anumit status.
     */
    public List<Masa> findByStatus(StatusMasa status) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Masa m WHERE m.status = :status ORDER BY m.numarMasa", Masa.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Salvează o masă nouă sau actualizează una existentă.
     */
    public void save(Masa masa) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (masa.getId() == null) {
                em.persist(masa);
            } else {
                em.merge(masa);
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
     * Șterge o masă.
     */
    public void delete(Masa masa) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Masa managed = em.find(Masa.class, masa.getId());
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
}

